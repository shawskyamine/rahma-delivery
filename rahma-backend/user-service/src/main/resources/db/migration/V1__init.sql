-- ============================================================
-- user-service — initial schema
-- tables: organizations, users, volunteer_profiles, donor_profiles, refresh_tokens
-- ============================================================

CREATE TABLE organizations (
    id                  UUID PRIMARY KEY,
    name                VARCHAR(255) NOT NULL,
    type                VARCHAR(32)  NOT NULL,
    registration_number VARCHAR(64),
    address             VARCHAR(255),
    city                VARCHAR(64),
    latitude            DOUBLE PRECISION,
    longitude           DOUBLE PRECISION,
    contact_email       VARCHAR(255),
    contact_phone       VARCHAR(32),
    verified            BOOLEAN      NOT NULL DEFAULT FALSE,
    verified_at         TIMESTAMPTZ,
    logo_url            VARCHAR(512),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_organizations_verified ON organizations(verified);
CREATE INDEX idx_organizations_city ON organizations(city);

CREATE TABLE users (
    id                  UUID PRIMARY KEY,
    email               VARCHAR(255),
    phone_number        VARCHAR(32)  NOT NULL,
    password_hash       VARCHAR(255) NOT NULL,
    full_name           VARCHAR(255) NOT NULL,
    role                VARCHAR(32)  NOT NULL,
    status              VARCHAR(32)  NOT NULL DEFAULT 'PENDING_VERIFICATION',
    preferred_language  VARCHAR(8)   NOT NULL DEFAULT 'FR',
    organization_id     UUID REFERENCES organizations(id) ON DELETE SET NULL,
    phone_verified      BOOLEAN      NOT NULL DEFAULT FALSE,
    last_login_at       TIMESTAMPTZ,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX uq_users_email ON users(email) WHERE email IS NOT NULL;
CREATE UNIQUE INDEX uq_users_phone ON users(phone_number);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_org ON users(organization_id);

CREATE TABLE volunteer_profiles (
    user_id                 UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    vehicle_type            VARCHAR(16) NOT NULL,
    max_radius_km           INT         NOT NULL DEFAULT 10,
    available               BOOLEAN     NOT NULL DEFAULT TRUE,
    current_latitude        DOUBLE PRECISION,
    current_longitude       DOUBLE PRECISION,
    last_location_at        TIMESTAMPTZ,
    deliveries_completed    INT         NOT NULL DEFAULT 0,
    rating                  DOUBLE PRECISION NOT NULL DEFAULT 5.0,
    id_verified             BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_volunteers_available ON volunteer_profiles(available);

CREATE TABLE donor_profiles (
    user_id                 UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    donor_type              VARCHAR(16) NOT NULL,
    total_donations_count   INT         NOT NULL DEFAULT 0,
    anonymous_by_default    BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE refresh_tokens (
    id              UUID PRIMARY KEY,
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash      VARCHAR(255) NOT NULL,
    expires_at      TIMESTAMPTZ NOT NULL,
    revoked         BOOLEAN NOT NULL DEFAULT FALSE,
    device_info     VARCHAR(255),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX uq_refresh_tokens_hash ON refresh_tokens(token_hash);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_expires ON refresh_tokens(expires_at);