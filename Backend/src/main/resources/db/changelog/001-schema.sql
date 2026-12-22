--liquibase formatted sql

--changeset customer-service:001-schema
CREATE TABLE staff (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    username varchar(20) NOT NULL CHECK (username ~ '^[a-zA-Z0-9]{8,20}$' AND username ~ '[0-9]' AND username ~ '[a-zA-Z]'),
    email varchar(254) NOT NULL,
    password_hash text NOT NULL,
    role varchar(16) NOT NULL CHECK (role IN ('ADMIN','MANAGER','CASHIER','CUSTOMER')),
    status varchar(16) NOT NULL CHECK (status IN ('PENDING','ACTIVE','BLOCKED')),
    failures int NOT NULL DEFAULT 0,
    locked_until timestamptz,
    approved_by uuid REFERENCES staff,
    approved_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet
);

CREATE TABLE sessions (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES staff,
    expires_at timestamptz NOT NULL
);

CREATE TABLE password_reset (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    digest text UNIQUE NOT NULL,
    user_id uuid UNIQUE NOT NULL REFERENCES staff,
    expires_at timestamptz NOT NULL
);

CREATE TABLE menu (
    role varchar(16) NOT NULL,
    path varchar(40) NOT NULL,
    position smallint NOT NULL,
    PRIMARY KEY(role,path)
);

CREATE TABLE customers (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    user_id uuid UNIQUE REFERENCES staff,
    first_name varchar(80) NOT NULL,
    last_name varchar(80) NOT NULL,
    identification varchar(13) UNIQUE NOT NULL CHECK(identification ~ '^[0-9]{10,13}$'),
    email varchar(254) NOT NULL,
    phone varchar(15) NOT NULL CHECK(phone ~ '^09[0-9]{8,13}$'),
    address varchar(100) NOT NULL CHECK(length(address)>=20),
    address_reference varchar(100) NOT NULL CHECK(length(address_reference)>=20),
    status varchar(8) NOT NULL DEFAULT 'ACTIVE' CHECK(status IN ('ACTIVE','INACTIVE')),
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet
);

CREATE TABLE registers (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    name varchar(80) NOT NULL,
    session_id uuid UNIQUE REFERENCES sessions ON DELETE SET NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet
);

CREATE TABLE assignments (
    register_id uuid NOT NULL REFERENCES registers,
    slot smallint NOT NULL CHECK(slot IN (1,2)),
    cashier_id uuid NOT NULL REFERENCES staff,
    PRIMARY KEY(register_id,slot),
    UNIQUE(register_id,cashier_id)
);

CREATE TABLE counters (
    prefix varchar(2) NOT NULL,
    business_day date NOT NULL,
    last_value int NOT NULL CHECK(last_value BETWEEN 1 AND 9999),
    PRIMARY KEY(prefix,business_day)
);

CREATE TABLE tickets (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    business_day date NOT NULL,
    code varchar(6) NOT NULL CHECK(code ~ '^[A-Z]{2}[0-9]{4}$'),
    customer_id uuid NOT NULL REFERENCES customers,
    cashier_id uuid REFERENCES staff,
    manager_id uuid REFERENCES staff,
    register_id uuid REFERENCES registers,
    type varchar(20) NOT NULL CHECK(type IN ('SUBSCRIPTION','PAYMENT','CHANGE_PLAN','CHANGE_METHOD','CANCELLATION')),
    status varchar(16) NOT NULL DEFAULT 'WAITING' CHECK(status IN ('WAITING','IN_PROGRESS','COMPLETED')),
    completed_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet,
    UNIQUE(business_day,code)
);

CREATE TABLE services (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    name varchar(80) NOT NULL,
    description varchar(256) NOT NULL,
    equipment varchar(256) NOT NULL,
    speed_mbps bigint NOT NULL CHECK(speed_mbps>0),
    price numeric(9,2) NOT NULL CHECK(price>0),
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet
);

CREATE TABLE methods (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    name varchar(80) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet
);

CREATE TABLE contracts (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    number bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    customer_id uuid NOT NULL REFERENCES customers,
    service_id uuid NOT NULL REFERENCES services,
    method_id uuid NOT NULL REFERENCES methods,
    previous_id uuid UNIQUE REFERENCES contracts,
    start_date date NOT NULL DEFAULT (now() AT TIME ZONE 'America/Guayaquil')::date,
    end_date date NOT NULL CHECK(end_date>=start_date),
    status varchar(16) NOT NULL DEFAULT 'ACTIVE'
        CHECK(status IN ('ACTIVE','RENEWED','REPLACED','CANCELLED')),
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet
);

CREATE TABLE payments (
    id uuid PRIMARY KEY DEFAULT uuidv7(),
    number bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    contract_id uuid NOT NULL REFERENCES contracts,
    ticket_id uuid NOT NULL UNIQUE REFERENCES tickets,
    amount numeric(9,2) NOT NULL CHECK(amount>0),
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
    created_ip inet,
    updated_at timestamptz,
    updated_by uuid,
    updated_ip inet,
    deleted_at timestamptz,
    deleted_by uuid,
    deleted_ip inet
);
