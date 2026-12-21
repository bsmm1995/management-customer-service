CREATE TABLE staff (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username varchar(20) NOT NULL CHECK (username ~ '^[a-zA-Z0-9]{8,20}$' AND username ~ '[0-9]' AND username ~ '[a-zA-Z]'),
    email varchar(254) NOT NULL,
    password_hash text NOT NULL,
    role varchar(16) NOT NULL CHECK (role IN ('ADMIN','MANAGER','CASHIER','CUSTOMER')),
    status varchar(16) NOT NULL CHECK (status IN ('PENDING','ACTIVE','BLOCKED')),
    failures int NOT NULL DEFAULT 0,
    locked_until timestamptz
);
CREATE UNIQUE INDEX staff_username ON staff (lower(username));
CREATE UNIQUE INDEX staff_email ON staff (lower(email));

CREATE TABLE sessions (
    id uuid PRIMARY KEY,
    user_id bigint NOT NULL REFERENCES staff,
    expires_at timestamptz NOT NULL
);
CREATE INDEX session_owner ON sessions(user_id,expires_at);
CREATE TABLE password_reset (
    digest text PRIMARY KEY,
    user_id bigint UNIQUE NOT NULL REFERENCES staff,
    expires_at timestamptz NOT NULL
);
CREATE TABLE menu (
    role varchar(16) NOT NULL,
    path varchar(40) NOT NULL,
    PRIMARY KEY(role,path)
);
INSERT INTO menu VALUES ('ADMIN','users'),('ADMIN','dashboard'),('ADMIN','registers'),
 ('MANAGER','users'),('MANAGER','registers'),('MANAGER','tickets'),
 ('CASHIER','registers'),('CASHIER','customers'),('CASHIER','tickets'),
 ('CASHIER','contracts'),('CASHIER','payments'),('CUSTOMER','tickets');

CREATE TABLE customers (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id bigint UNIQUE REFERENCES staff,
    first_name varchar(80) NOT NULL,
    last_name varchar(80) NOT NULL,
    identification varchar(13) UNIQUE NOT NULL CHECK(identification ~ '^[0-9]{10,13}$'),
    email varchar(254) NOT NULL,
    phone varchar(15) NOT NULL CHECK(phone ~ '^09[0-9]{8,13}$'),
    address varchar(100) NOT NULL CHECK(length(address)>=20),
    address_reference varchar(100) NOT NULL CHECK(length(address_reference)>=20),
    version bigint NOT NULL DEFAULT 0
);
CREATE TABLE registers (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name varchar(80) NOT NULL UNIQUE,
    session_id uuid UNIQUE REFERENCES sessions ON DELETE SET NULL
);
INSERT INTO registers(name) VALUES ('A01'),('A02'),('B01');
CREATE TABLE assignments (
    register_id bigint NOT NULL REFERENCES registers,
    slot smallint NOT NULL CHECK(slot IN (1,2)),
    cashier_id bigint NOT NULL REFERENCES staff,
    PRIMARY KEY(register_id,slot),
    UNIQUE(register_id,cashier_id)
);
CREATE TABLE counters (
    prefix varchar(2) NOT NULL,
    business_day date NOT NULL,
    last_value int NOT NULL CHECK(last_value BETWEEN 1 AND 9999),
    PRIMARY KEY(prefix,business_day)
);
CREATE FUNCTION next_ticket(prefix_code varchar, day_key date) RETURNS text
LANGUAGE sql AS $$
    INSERT INTO counters VALUES(prefix_code,day_key,1)
    ON CONFLICT(prefix,business_day) DO UPDATE SET last_value=counters.last_value+1
    RETURNING prefix || lpad(last_value::text,4,'0')
$$;

CREATE TABLE tickets (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    business_day date NOT NULL,
    code varchar(6) NOT NULL CHECK(code ~ '^[A-Z]{2}[0-9]{4}$'),
    customer_id bigint NOT NULL REFERENCES customers,
    cashier_id bigint REFERENCES staff,
    manager_id bigint REFERENCES staff,
    register_id bigint REFERENCES registers,
    type varchar(20) NOT NULL CHECK(type IN ('SUBSCRIPTION','PAYMENT','CHANGE_PLAN','CHANGE_METHOD','CANCELLATION')),
    status varchar(16) NOT NULL DEFAULT 'WAITING' CHECK(status IN ('WAITING','IN_PROGRESS','COMPLETED')),
    completed_at timestamptz,
    UNIQUE(business_day,code)
);
CREATE TABLE services (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name varchar(80) NOT NULL UNIQUE,
    description varchar(256) NOT NULL,
    equipment varchar(256) NOT NULL,
    speed_mbps bigint NOT NULL CHECK(speed_mbps>0),
    price numeric(9,2) NOT NULL CHECK(price>0)
);
INSERT INTO services(name,description,equipment,speed_mbps,price) VALUES
 ('Fiber 100','Residential fiber','Optical router',100,19.99),
 ('Fiber 300','Residential fiber','Wi-Fi 6 router',300,29.99),
 ('Fiber 600','Residential fiber','Wi-Fi 6 router and extender',600,39.99);
CREATE TABLE methods (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name varchar(80) NOT NULL UNIQUE
);
INSERT INTO methods(name) VALUES ('CASH'),('CARD'),('BANK_TRANSFER');
CREATE TABLE contracts (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id bigint NOT NULL REFERENCES customers,
    service_id bigint NOT NULL REFERENCES services,
    method_id bigint NOT NULL REFERENCES methods,
    previous_id bigint UNIQUE REFERENCES contracts,
    start_date date NOT NULL DEFAULT (now() AT TIME ZONE 'America/Guayaquil')::date,
    end_date date NOT NULL CHECK(end_date>=start_date),
    status varchar(16) NOT NULL DEFAULT 'ACTIVE'
        CHECK(status IN ('ACTIVE','RENEWED','REPLACED','CANCELLED'))
);
CREATE TABLE payments (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_id bigint NOT NULL REFERENCES contracts,
    ticket_id bigint NOT NULL UNIQUE REFERENCES tickets,
    amount numeric(9,2) NOT NULL CHECK(amount>0)
);

CREATE FUNCTION audit_change() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    actor bigint := coalesce(nullif(current_setting('app.actor',true),''),'0')::bigint;
    ip inet := nullif(current_setting('app.ip',true),'')::inet;
BEGIN
    IF TG_OP='INSERT' THEN
        NEW.created_at := now(); NEW.created_by := actor; NEW.created_ip := ip;
    ELSIF NEW.deleted_at IS NOT NULL AND OLD.deleted_at IS NULL THEN
        NEW.deleted_by := actor; NEW.deleted_ip := ip;
    ELSE
        NEW.updated_at := now(); NEW.updated_by := actor; NEW.updated_ip := ip;
    END IF;
    RETURN NEW;
END $$;
DO $$
DECLARE
    relation text;
BEGIN
    FOREACH relation IN ARRAY ARRAY['staff','customers','registers','tickets','services','methods','contracts','payments']
    LOOP
        EXECUTE format('ALTER TABLE %I ADD created_at timestamptz NOT NULL DEFAULT now(),
            ADD created_by bigint NOT NULL DEFAULT 0, ADD created_ip inet,
            ADD updated_at timestamptz, ADD updated_by bigint, ADD updated_ip inet,
            ADD deleted_at timestamptz, ADD deleted_by bigint, ADD deleted_ip inet',relation);
        EXECUTE format('CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON %I
            FOR EACH ROW EXECUTE FUNCTION audit_change()',relation);
    END LOOP;
END $$;
