CREATE UNIQUE INDEX busy_counter ON tickets(register_id) WHERE status='IN_PROGRESS' AND deleted_at IS NULL;
CREATE UNIQUE INDEX busy_cashier ON tickets(cashier_id) WHERE status='IN_PROGRESS' AND deleted_at IS NULL;
CREATE INDEX queue_by_customer ON tickets(customer_id,id DESC) WHERE deleted_at IS NULL;
CREATE INDEX queue_by_cashier ON tickets(cashier_id,id DESC) WHERE deleted_at IS NULL;
CREATE INDEX daily_work ON tickets(completed_at,manager_id) WHERE status='COMPLETED';
CREATE INDEX queue_code ON tickets(code) WHERE deleted_at IS NULL;
CREATE INDEX active_agreements ON contracts(customer_id,end_date) WHERE status IN ('ACTIVE','RENEWED') AND deleted_at IS NULL;
CREATE INDEX contract_payments ON payments(contract_id,id DESC);
CREATE INDEX assigned_cashier ON assignments(cashier_id);
CREATE INDEX pending_approval ON staff(created_by,id) WHERE status='PENDING' AND deleted_at IS NULL;
CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE INDEX customer_name_search ON customers USING gin
 ((first_name || ' ' || last_name) gin_trgm_ops) WHERE deleted_at IS NULL;
