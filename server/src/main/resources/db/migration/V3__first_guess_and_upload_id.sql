ALTER TABLE detections
    ADD COLUMN revealed_profile_id uuid REFERENCES cat_profiles(id) ON DELETE SET NULL,
    ADD COLUMN revealed_state      detection_identity_state,
    ADD COLUMN revealed_name       text;

UPDATE detections SET revealed_profile_id = profile_id, revealed_state = identity_state;

ALTER TABLE detections ALTER COLUMN revealed_state SET NOT NULL;

ALTER TABLE captures ADD COLUMN client_upload_id uuid;

CREATE UNIQUE INDEX captures_shooter_upload_idx ON captures (shooter_id, client_upload_id);
