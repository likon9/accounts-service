CREATE TABLE account_operations(
                                   account_operation_id UUID PRIMARY KEY NOT NULL,
                                   account_id           UUID NOT NULL REFERENCES accounts(account_id),
                                   type                 VARCHAR(16) NOT NULL,
                                   amount               NUMERIC(19,4) NOT NULL CHECK (amount > 0),
                                   balance_after        NUMERIC(19,4) NOT NULL,
                                   transfer_id          UUID NOT NULL,
                                   description          VARCHAR(255) NULL,
                                   created_at           TIMESTAMP WITH TIME ZONE NOT NULL,
                                   CONSTRAINT uq_account_operations_account_transfer_type
                                       UNIQUE (account_id, transfer_id, type)
);