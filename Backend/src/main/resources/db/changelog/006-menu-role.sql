--liquibase formatted sql

--changeset customer-service:006-menu-role
-- A misspelled role would leave its menu empty without any error.
ALTER TABLE menu ADD CONSTRAINT menu_role_check CHECK(role IN ('ADMIN','MANAGER','CASHIER','CUSTOMER'));
