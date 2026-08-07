-- SQL migration to safely update payments_status_check check constraint

ALTER TABLE payments
DROP CONSTRAINT IF EXISTS payments_status_check;

ALTER TABLE payments
ADD CONSTRAINT payments_status_check
CHECK (
    status IN (
        'PENDING',
        'SUCCESS',
        'FAILED',
        'REFUNDED'
    )
);
