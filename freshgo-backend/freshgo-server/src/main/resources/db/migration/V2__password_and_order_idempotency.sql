ALTER TABLE employee
    MODIFY COLUMN password varchar(100) NOT NULL COMMENT 'BCrypt password or legacy MD5 password';

ALTER TABLE orders
    ADD COLUMN request_id varchar(64) DEFAULT NULL COMMENT 'client idempotency key' AFTER user_id,
    ADD UNIQUE KEY uk_orders_user_request_id (user_id, request_id);
