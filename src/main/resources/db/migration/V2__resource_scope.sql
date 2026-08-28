ALTER TABLE financial_transactions ADD COLUMN tenant_id VARCHAR(80);
ALTER TABLE financial_transactions ADD COLUMN owner_user_id UUID;
CREATE INDEX idx_financial_transactions_tenant ON financial_transactions(tenant_id);
