-- ============================================================
-- inventory-service — initial schema
-- tables: warehouses, products, stock_items, stock_movements,
--         basket_templates, basket_template_items, assembled_baskets
-- ============================================================

CREATE TABLE warehouses (
    id                  UUID PRIMARY KEY,
    organization_id     UUID NOT NULL,
    name                VARCHAR(255) NOT NULL,
    address             VARCHAR(255),
    city                VARCHAR(64),
    latitude            DOUBLE PRECISION NOT NULL,
    longitude           DOUBLE PRECISION NOT NULL,
    location            GEOGRAPHY(POINT, 4326),
    capacity_units      INT NOT NULL DEFAULT 0,
    manager_user_id     UUID,
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_warehouses_org ON warehouses(organization_id);
CREATE INDEX idx_warehouses_active ON warehouses(active);
CREATE INDEX idx_warehouses_location ON warehouses USING GIST(location);

CREATE TABLE products (
    id                      UUID PRIMARY KEY,
    name                    VARCHAR(255) NOT NULL,
    name_ar                 VARCHAR(255),
    name_fr                 VARCHAR(255),
    category                VARCHAR(32) NOT NULL,
    unit                    VARCHAR(16) NOT NULL,
    perishable              BOOLEAN NOT NULL DEFAULT FALSE,
    default_shelf_life_days INT,
    barcode                 VARCHAR(64),
    essential               BOOLEAN NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX uq_products_barcode ON products(barcode) WHERE barcode IS NOT NULL;
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_essential ON products(essential);
CREATE INDEX idx_products_name ON products(name);

CREATE TABLE stock_items (
    id                  UUID PRIMARY KEY,
    warehouse_id        UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    product_id          UUID NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    quantity            NUMERIC(12,3) NOT NULL DEFAULT 0,
    reserved_quantity   NUMERIC(12,3) NOT NULL DEFAULT 0,
    min_threshold       NUMERIC(12,3) NOT NULL DEFAULT 0,
    batch_number        VARCHAR(64),
    expiry_date         DATE,
    source_donation_id  UUID,
    version             BIGINT NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_stock_non_negative CHECK (quantity >= 0 AND reserved_quantity >= 0 AND reserved_quantity <= quantity)
);
CREATE INDEX idx_stock_warehouse ON stock_items(warehouse_id);
CREATE INDEX idx_stock_product ON stock_items(product_id);
CREATE INDEX idx_stock_expiry ON stock_items(expiry_date) WHERE expiry_date IS NOT NULL;
CREATE INDEX idx_stock_low ON stock_items(warehouse_id) WHERE quantity <= min_threshold;

CREATE TABLE stock_movements (
    id              UUID PRIMARY KEY,
    stock_item_id   UUID NOT NULL REFERENCES stock_items(id) ON DELETE CASCADE,
    type            VARCHAR(16) NOT NULL,
    quantity        NUMERIC(12,3) NOT NULL,
    reference_type  VARCHAR(16),
    reference_id    UUID,
    performed_by    UUID,
    reason          VARCHAR(255),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_movements_stock ON stock_movements(stock_item_id);
CREATE INDEX idx_movements_reference ON stock_movements(reference_type, reference_id);

CREATE TABLE basket_templates (
    id                      UUID PRIMARY KEY,
    organization_id         UUID NOT NULL,
    name                    VARCHAR(255) NOT NULL,
    description             VARCHAR(1024),
    target_household_size   INT NOT NULL DEFAULT 4,
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_basket_templates_org ON basket_templates(organization_id);
CREATE INDEX idx_basket_templates_active ON basket_templates(active);

CREATE TABLE basket_template_items (
    id              UUID PRIMARY KEY,
    template_id     UUID NOT NULL REFERENCES basket_templates(id) ON DELETE CASCADE,
    product_id      UUID NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    quantity        NUMERIC(12,3) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_basket_items_template ON basket_template_items(template_id);

CREATE TABLE assembled_baskets (
    id              UUID PRIMARY KEY,
    template_id     UUID NOT NULL REFERENCES basket_templates(id) ON DELETE RESTRICT,
    warehouse_id    UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    quantity        INT NOT NULL,
    assembled_by    UUID NOT NULL,
    assembled_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_assembled_baskets_warehouse ON assembled_baskets(warehouse_id);
CREATE INDEX idx_assembled_baskets_template ON assembled_baskets(template_id);