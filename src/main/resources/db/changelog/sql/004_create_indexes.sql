CREATE INDEX idx_accounts_customer_id ON accounts(customer_id);

CREATE INDEX idx_account_operations_account_created
    ON account_operations(account_id, created_at DESC);