--liquibase formatted sql

--changeset customer-service:002-functions-and-triggers splitStatements:false
CREATE FUNCTION next_ticket(prefix_code varchar, day_key date) RETURNS text
LANGUAGE sql AS $$
    INSERT INTO counters VALUES(prefix_code,day_key,1)
    ON CONFLICT(prefix,business_day) DO UPDATE SET last_value=counters.last_value+1
    RETURNING prefix || lpad(last_value::text,4,'0')
$$;

CREATE FUNCTION audit_change() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    actor uuid := coalesce(nullif(current_setting('app.actor',true),''),'00000000-0000-0000-0000-000000000000')::uuid;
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

CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON staff
    FOR EACH ROW EXECUTE FUNCTION audit_change();
CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON customers
    FOR EACH ROW EXECUTE FUNCTION audit_change();
CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON registers
    FOR EACH ROW EXECUTE FUNCTION audit_change();
CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON tickets
    FOR EACH ROW EXECUTE FUNCTION audit_change();
CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON services
    FOR EACH ROW EXECUTE FUNCTION audit_change();
CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON methods
    FOR EACH ROW EXECUTE FUNCTION audit_change();
CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON contracts
    FOR EACH ROW EXECUTE FUNCTION audit_change();
CREATE TRIGGER audit_row BEFORE INSERT OR UPDATE ON payments
    FOR EACH ROW EXECUTE FUNCTION audit_change();
