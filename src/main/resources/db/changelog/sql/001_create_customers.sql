CREATE TABLE customers(
                          customer_id UUID PRIMARY KEY NOT NULL,
                          first_name  VARCHAR(100) NOT NULL,
                          last_name   VARCHAR(100) NOT NULL,
                          email       VARCHAR(254) UNIQUE NOT NULL,
                          phone       VARCHAR(16) NOT NULL,
                          birth_date  DATE NOT NULL,
                          created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);