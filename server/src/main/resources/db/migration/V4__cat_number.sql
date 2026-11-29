CREATE SEQUENCE cat_profiles_number_seq;

ALTER TABLE cat_profiles ADD COLUMN number integer;

UPDATE cat_profiles p
SET number = ordered.n
FROM (SELECT id, row_number() OVER (ORDER BY created_at, id::text) AS n FROM cat_profiles) ordered
WHERE p.id = ordered.id;

SELECT setval('cat_profiles_number_seq', COALESCE((SELECT max(number) FROM cat_profiles), 0) + 1, false);

ALTER TABLE cat_profiles
    ALTER COLUMN number SET DEFAULT nextval('cat_profiles_number_seq'),
    ALTER COLUMN number SET NOT NULL,
    ADD CONSTRAINT cat_profiles_number_key UNIQUE (number);

ALTER SEQUENCE cat_profiles_number_seq OWNED BY cat_profiles.number;
