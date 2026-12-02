CREATE TABLE accounts(
                         account_id   UUID PRIMARY KEY NOT NULL,
                         customer_id  UUID NOT NULL REFERENCES customers(customer_id),
                         number       VARCHAR(20) UNIQUE NOT NULL,
                         currency     VARCHAR(3) NOT NULL,
                         balance      NUMERIC(19,4) NOT NULL CHECK (balance >= 0),
                         status       VARCHAR(16) NOT NULL,
                         block_reason VARCHAR(255) NULL,
                         version      BIGINT NOT NULL,
                         created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
                         updated_at   TIMESTAMP WITH TIME ZONE NOT NULL
);