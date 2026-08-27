CREATE TABLE financial_transactions (
  id UUID PRIMARY KEY,
  name VARCHAR(160) NOT NULL,
  status VARCHAR(40) NOT NULL,
  details TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_financial_transactions_status ON financial_transactions(status);