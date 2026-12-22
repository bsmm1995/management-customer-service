--liquibase formatted sql

--changeset customer-service:005-contract-price
-- The backfill is not a change made by a person, so it leaves the audit metadata alone.
ALTER TABLE contracts ADD COLUMN monthly_price numeric(9,2) CHECK(monthly_price>0);
ALTER TABLE contracts DISABLE TRIGGER audit_row;
UPDATE contracts SET monthly_price=(SELECT price FROM services WHERE services.id=contracts.service_id);
ALTER TABLE contracts ENABLE TRIGGER audit_row;
ALTER TABLE contracts ALTER COLUMN monthly_price SET NOT NULL;

--changeset customer-service:005-ticket-capacity splitStatements:false
-- Returns null once the four digits of a prefix are used up for the day.
CREATE OR REPLACE FUNCTION next_ticket(prefix_code varchar, day_key date) RETURNS text
LANGUAGE sql AS $$
    INSERT INTO counters VALUES(prefix_code,day_key,1)
    ON CONFLICT(prefix,business_day) DO UPDATE SET last_value=counters.last_value+1 WHERE counters.last_value<9999
    RETURNING prefix || lpad(last_value::text,4,'0')
$$;
