CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    url TEXT NOT NULL,
    name VARCHAR(255),
    target_price NUMERIC(12, 2),
    site_key VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE price_records (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES products (id),
    price NUMERIC(12, 2),
    status VARCHAR(20) NOT NULL,
    scraped_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_price_records_product_id_scraped_at ON price_records (product_id, scraped_at DESC);

CREATE TABLE price_alerts (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES products (id),
    reason VARCHAR(20) NOT NULL,
    previous_price NUMERIC(12, 2),
    new_price NUMERIC(12, 2),
    triggered_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_price_alerts_product_id ON price_alerts (product_id);
