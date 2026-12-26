-- Rename existing columns without losing their values or creating duplicates.
DO $$
DECLARE
    old_name TEXT;
    new_name TEXT;
BEGIN
    FOR old_name, new_name IN
        SELECT * FROM (VALUES ('customer_code', 'no'), ('phone', 'phone_no'), ('pincode', 'postal_code')) AS names(old_name, new_name)
    LOOP
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'business_customers' AND column_name = old_name) THEN
            IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'business_customers' AND column_name = new_name) THEN
                RAISE EXCEPTION 'Both business_customers.% and % exist; reconcile their data before migrating', old_name, new_name;
            END IF;
            EXECUTE format('ALTER TABLE business_customers RENAME COLUMN %I TO %I', old_name, new_name);
        ELSIF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'business_customers' AND column_name = new_name) THEN
            RAISE EXCEPTION 'Expected business_customers.% or % to exist', old_name, new_name;
        END IF;
    END LOOP;
END $$;

-- New required request fields remain nullable for historical records.
-- No fabricated address/state-code values are backfilled.
ALTER TABLE business_customers
    ADD COLUMN IF NOT EXISTS address2 VARCHAR(500),
    ADD COLUMN IF NOT EXISTS state_code VARCHAR(20),
    ADD COLUMN IF NOT EXISTS ops_rep VARCHAR(120),
    ADD COLUMN IF NOT EXISTS sales_code VARCHAR(64),
    ADD COLUMN IF NOT EXISTS contact_person_phone_no VARCHAR(40);

ALTER TABLE business_customer_locations
    ADD COLUMN IF NOT EXISTS customer_posting_group VARCHAR(64),
    ADD COLUMN IF NOT EXISTS gen_business_posting_group VARCHAR(64),
    ADD COLUMN IF NOT EXISTS payment_term VARCHAR(64),
    ADD COLUMN IF NOT EXISTS gsn_no VARCHAR(64),
    ADD COLUMN IF NOT EXISTS customer_group_code VARCHAR(64);
