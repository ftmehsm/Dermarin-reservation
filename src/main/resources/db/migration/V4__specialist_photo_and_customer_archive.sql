ALTER TABLE specialists ADD COLUMN IF NOT EXISTS photo_url text;
ALTER TABLE customers ADD COLUMN IF NOT EXISTS archived boolean NOT NULL DEFAULT false;
