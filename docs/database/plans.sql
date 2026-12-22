-- Run on representative test data after ANALYZE. Compare row estimates, reads and execution times.
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, first_name, last_name FROM customers
WHERE deleted_at IS NULL AND (first_name || ' ' || last_name) ILIKE '%rivera%' ESCAPE '!'
ORDER BY id DESC LIMIT 10 OFFSET 0;

EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM customers
WHERE deleted_at IS NULL AND (first_name || ' ' || last_name) ILIKE '%rivera%' ESCAPE '!';

EXPLAIN (ANALYZE, BUFFERS)
SELECT id, code, status FROM tickets
WHERE deleted_at IS NULL AND cashier_id = (SELECT id FROM staff WHERE role = 'CASHIER' ORDER BY id LIMIT 1)
ORDER BY id DESC LIMIT 10;

EXPLAIN (ANALYZE, BUFFERS)
SELECT id, amount FROM payments WHERE contract_id = (SELECT id FROM contracts ORDER BY id LIMIT 1) AND deleted_at IS NULL
ORDER BY id DESC LIMIT 10;
