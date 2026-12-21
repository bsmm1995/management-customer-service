ALTER TABLE customers ADD COLUMN status varchar(8) NOT NULL DEFAULT 'ACTIVE'
    CHECK(status IN ('ACTIVE','INACTIVE'));
INSERT INTO menu(role,path) VALUES ('MANAGER','cashiers');
CREATE INDEX active_cashiers ON staff(id DESC) WHERE role='CASHIER' AND status='ACTIVE' AND deleted_at IS NULL;
