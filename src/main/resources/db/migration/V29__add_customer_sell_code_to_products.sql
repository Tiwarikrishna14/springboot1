ALTER TABLE products
    ADD COLUMN IF NOT EXISTS customer_sell_code VARCHAR(100);
