-- ============================================================
-- donation-service — initial schema
-- tables: campaigns, donations, donation_items,
--         distribution_points, distribution_point_commits
-- ============================================================

CREATE TABLE campaigns (
    id                  UUID PRIMARY KEY,
    organization_id     UUID NOT NULL,
    title               VARCHAR(255) NOT NULL,
    title_ar            VARCHAR(255),
    title_fr            VARCHAR(255),
    description         VARCHAR(2048),
    type                VARCHAR(32) NOT NULL,
    status              VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    scenario            VARCHAR(32) NOT NULL DEFAULT 'MOROCCO_RAMADAN',
    target_quantity     NUMERIC(12,3),
    collected_quantity  NUMERIC(12,3) NOT NULL DEFAULT 0,
    target_amount       NUMERIC(12,2),
    collected_amount    NUMERIC(12,2) NOT NULL DEFAULT 0,
    start_date          DATE NOT NULL,
    end_date            DATE,
    cover_image_url     VARCHAR(512),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_campaigns_org ON campaigns(organization_id);
CREATE INDEX idx_campaigns_status ON campaigns(status);
CREATE INDEX idx_campaigns_scenario ON campaigns(scenario);

CREATE TABLE donations (
    id                      UUID PRIMARY KEY,
    donor_id                UUID NOT NULL,
    organization_id         UUID,
    campaign_id             UUID REFERENCES campaigns(id) ON DELETE SET NULL,
    type                    VARCHAR(32) NOT NULL,
    status                  VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    scenario                VARCHAR(32) NOT NULL DEFAULT 'MOROCCO_RAMADAN',
    pickup_address          VARCHAR(512),
    pickup_latitude         DOUBLE PRECISION,
    pickup_longitude        DOUBLE PRECISION,
    pickup_window_start     TIMESTAMPTZ,
    pickup_window_end       TIMESTAMPTZ,
    expires_at              TIMESTAMPTZ,
    amount                  NUMERIC(12,2),
    currency                VARCHAR(8),
    anonymous               BOOLEAN NOT NULL DEFAULT FALSE,
    notes                   VARCHAR(2048),
    published_at            TIMESTAMPTZ,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_donations_donor ON donations(donor_id);
CREATE INDEX idx_donations_campaign ON donations(campaign_id);
CREATE INDEX idx_donations_status ON donations(status);
CREATE INDEX idx_donations_scenario ON donations(scenario);
CREATE INDEX idx_donations_expires ON donations(expires_at) WHERE expires_at IS NOT NULL;
CREATE INDEX idx_donations_published ON donations(published_at) WHERE published_at IS NOT NULL;

CREATE TABLE donation_items (
    id              UUID PRIMARY KEY,
    donation_id     UUID NOT NULL REFERENCES donations(id) ON DELETE CASCADE,
    product_name    VARCHAR(255) NOT NULL,
    category        VARCHAR(32) NOT NULL,
    quantity        NUMERIC(12,3) NOT NULL,
    unit            VARCHAR(16) NOT NULL,
    perishable      BOOLEAN NOT NULL DEFAULT FALSE,
    expiry_date     DATE,
    allergens       VARCHAR(512),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_donation_items_donation ON donation_items(donation_id);
CREATE INDEX idx_donation_items_category ON donation_items(category);

CREATE TABLE distribution_points (
    id                  UUID PRIMARY KEY,
    organization_id     UUID NOT NULL,
    name                VARCHAR(255) NOT NULL,
    address             VARCHAR(512),
    city                VARCHAR(64),
    latitude            DOUBLE PRECISION NOT NULL,
    longitude           DOUBLE PRECISION NOT NULL,
    location            GEOGRAPHY(POINT, 4326),
    date                DATE NOT NULL,
    service_start_time  TIME NOT NULL,
    meals_capacity      INT NOT NULL DEFAULT 0,
    meals_committed     INT NOT NULL DEFAULT 0,
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_distribution_points_org ON distribution_points(organization_id);
CREATE INDEX idx_distribution_points_date ON distribution_points(date);
CREATE INDEX idx_distribution_points_city ON distribution_points(city);
CREATE INDEX idx_distribution_points_location ON distribution_points USING GIST(location);
CREATE INDEX idx_distribution_points_active ON distribution_points(active);

CREATE TABLE distribution_point_commits (
    id                      UUID PRIMARY KEY,
    distribution_point_id   UUID NOT NULL REFERENCES distribution_points(id) ON DELETE CASCADE,
    donation_id             UUID NOT NULL REFERENCES donations(id) ON DELETE CASCADE,
    meals                   INT NOT NULL,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_dp_commits_point ON distribution_point_commits(distribution_point_id);
CREATE INDEX idx_dp_commits_donation ON distribution_point_commits(donation_id);