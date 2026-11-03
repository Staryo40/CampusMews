CREATE EXTENSION IF NOT EXISTS vector;

CREATE TYPE detection_identity_state AS ENUM ('wild', 'suspected', 'matched', 'confirmed');

CREATE TABLE users (
    id                  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    username            text UNIQUE,
    avatar_key          text,
    created_at          timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE oauth_accounts (
    user_id             uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider            text NOT NULL,
    provider_account_id text NOT NULL,
    PRIMARY KEY         (user_id, provider),
    UNIQUE              (provider, provider_account_id)
 );

CREATE TABLE captures (
    id                  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    shooter_id          uuid NOT NULL REFERENCES users(id),
    image_key           text NOT NULL,
    lat                 double precision NOT NULL,
    lon                 double precision NOT NULL,
    taken_at            timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE cat_profiles (
    id                  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name                text,
    cover_capture_id    uuid REFERENCES captures(id) ON DELETE SET NULL,
    created_at          timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE detections (
    id                  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    capture_id          uuid NOT NULL REFERENCES captures(id) ON DELETE CASCADE,
    box_x1              integer NOT NULL, box_y1              integer NOT NULL,
    box_x2              integer NOT NULL, box_y2              integer NOT NULL,
    profile_id          uuid NOT NULL REFERENCES cat_profiles(id),
    identity_state      detection_identity_state NOT NULL,
    is_revealed         boolean NOT NULL default false
);

CREATE TABLE embeddings (
    detection_id        uuid NOT NULL REFERENCES detections(id) ON DELETE CASCADE,
    embedding_version   text NOT NULL,
    vector              vector NOT NULL,
    PRIMARY KEY         (detection_id, embedding_version)
);

CREATE TABLE zones (
    id                  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name                text NOT NULL,
    shape               jsonb NOT NULL
);

CREATE INDEX ON detections (capture_id);
CREATE INDEX ON detections (profile_id);
CREATE INDEX ON captures (shooter_id);