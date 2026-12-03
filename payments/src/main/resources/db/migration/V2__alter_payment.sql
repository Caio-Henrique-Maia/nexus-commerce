ALTER TABLE payments
    alter column payment_method drop not null;
ALTER TABLE payments
    alter column paid_amount drop not null;
ALTER TABLE payments
    add column order_total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0;