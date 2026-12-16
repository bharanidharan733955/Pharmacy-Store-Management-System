-- Migration: Preserve historical batch-wise selling prices and COGS per invoice item
-- Safe for existing PostgreSQL databases: uses IF NOT EXISTS and preserves all existing records.

ALTER TABLE invoices
    ADD COLUMN IF NOT EXISTS refunded_amount DOUBLE PRECISION DEFAULT 0.0,
    ADD COLUMN IF NOT EXISTS returned_quantity INTEGER DEFAULT 0;

ALTER TABLE medicines
    ADD COLUMN IF NOT EXISTS profit_percentage DOUBLE PRECISION DEFAULT 25.0;

ALTER TABLE purchase_order_items
    ADD COLUMN IF NOT EXISTS profit_percentage DOUBLE PRECISION;

ALTER TABLE purchase_logs
    ADD COLUMN IF NOT EXISTS profit_percentage DOUBLE PRECISION;

CREATE TABLE IF NOT EXISTS invoice_items (
    id BIGSERIAL PRIMARY KEY,
    invoice_id VARCHAR(40) NOT NULL REFERENCES invoices(invoice_id) ON DELETE CASCADE,
    medicine_id VARCHAR(40) NOT NULL,
    medicine_name VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL,
    batch_number VARCHAR(60) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    returned_quantity INTEGER NOT NULL DEFAULT 0 CHECK (returned_quantity >= 0),
    unit_selling_price NUMERIC(12, 2) NOT NULL,
    gst_percent NUMERIC(5, 2) NOT NULL,
    discount_amount NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    net_subtotal NUMERIC(12, 2) NOT NULL,
    gst_amount NUMERIC(12, 2) NOT NULL,
    refunded_subtotal NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    unit_cost_at_sale NUMERIC(12, 4),
    cost_missing BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_invoice_items_invoice_id ON invoice_items(invoice_id);
CREATE INDEX IF NOT EXISTS idx_invoice_items_medicine_id ON invoice_items(medicine_id);
CREATE INDEX IF NOT EXISTS idx_invoice_items_batch_number ON invoice_items(batch_number);
CREATE INDEX IF NOT EXISTS idx_invoice_items_category ON invoice_items(category);

-- Safe backfill for legacy single-batch invoices that do not yet have invoice_items rows.
-- Multi-batch or missing-cost records are flagged with cost_missing = TRUE rather than assuming zero cost.
INSERT INTO invoice_items (
    invoice_id,
    medicine_id,
    medicine_name,
    category,
    batch_number,
    quantity,
    returned_quantity,
    unit_selling_price,
    gst_percent,
    discount_amount,
    net_subtotal,
    gst_amount,
    refunded_subtotal,
    unit_cost_at_sale,
    cost_missing
)
SELECT
    i.invoice_id,
    COALESCE(i.medicine_id, 'UNKNOWN'),
    i.medicine_name,
    COALESCE(m.category, 'Uncategorized'),
    COALESCE(i.batch_number, 'UNKNOWN'),
    GREATEST(i.quantity, 1),
    COALESCE(i.returned_quantity, 0),
    ROUND((COALESCE(i.subtotal_amount, i.total_amount) / GREATEST(i.quantity, 1))::numeric, 2),
    COALESCE(m.gst_percent, 12.0),
    0.00,
    ROUND(COALESCE(i.subtotal_amount, i.total_amount)::numeric, 2),
    ROUND(COALESCE(i.gst_amount, 0.0)::numeric, 2),
    ROUND(COALESCE(i.refunded_amount, 0.0)::numeric, 2),
    cost_lookup.weighted_unit_cost,
    (cost_lookup.weighted_unit_cost IS NULL)
FROM invoices i
LEFT JOIN medicines m ON UPPER(m.id) = UPPER(i.medicine_id)
LEFT JOIN LATERAL (
    SELECT
        CASE
            WHEN SUM(CASE WHEN p.unit_cost > 0 THEN p.quantity ELSE 0 END) > 0
            THEN ROUND(
                (SUM(CASE WHEN p.unit_cost > 0 THEN p.quantity * p.unit_cost ELSE 0 END)
                 / SUM(CASE WHEN p.unit_cost > 0 THEN p.quantity ELSE 0 END))::numeric,
                4
            )
            ELSE NULL
        END AS weighted_unit_cost
    FROM purchase_logs p
    WHERE UPPER(p.batch_number) = UPPER(i.batch_number)
      AND UPPER(COALESCE(p.approval_status, 'APPROVED')) = 'APPROVED'
) cost_lookup ON (i.batch_number IS NOT NULL AND POSITION(',' IN i.batch_number) = 0)
WHERE NOT EXISTS (
    SELECT 1 FROM invoice_items ii WHERE ii.invoice_id = i.invoice_id
);
