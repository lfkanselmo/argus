-- Al dejar de seguir un producto se borran también su histórico de precios y sus alertas
ALTER TABLE price_records
    DROP CONSTRAINT price_records_product_id_fkey,
    ADD CONSTRAINT price_records_product_id_fkey
        FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE;

ALTER TABLE price_alerts
    DROP CONSTRAINT price_alerts_product_id_fkey,
    ADD CONSTRAINT price_alerts_product_id_fkey
        FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE;
