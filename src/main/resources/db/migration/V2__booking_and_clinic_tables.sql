CREATE TABLE IF NOT EXISTS clinic_hours(id uuid PRIMARY KEY,weekday int NOT NULL CHECK(weekday BETWEEN 1 AND 7),starts time NOT NULL,ends time NOT NULL CHECK(ends>starts));
CREATE TABLE IF NOT EXISTS specialist_hours(id uuid PRIMARY KEY,specialist_id uuid NOT NULL REFERENCES specialists(id),weekday int NOT NULL CHECK(weekday BETWEEN 1 AND 7),starts time NOT NULL,ends time NOT NULL CHECK(ends>starts));
CREATE TABLE IF NOT EXISTS calendar_exceptions(id uuid PRIMARY KEY,specialist_id uuid REFERENCES specialists(id),starts_at timestamptz NOT NULL,ends_at timestamptz NOT NULL CHECK(ends_at>starts_at),kind varchar(24) NOT NULL,note varchar(300));
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS idempotency_key varchar(160);
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS hold_expires_at timestamptz;
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS customer_note varchar(1000);
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS internal_note text;
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS cancellation_reason varchar(500);
CREATE UNIQUE INDEX IF NOT EXISTS appointments_idempotency_unique ON appointments(idempotency_key) WHERE idempotency_key IS NOT NULL;
CREATE TABLE IF NOT EXISTS appointment_history(id uuid PRIMARY KEY,appointment_id uuid NOT NULL REFERENCES appointments(id),from_status varchar(20),to_status varchar(20) NOT NULL,actor varchar(160) NOT NULL,reason varchar(500),created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE IF NOT EXISTS payments(id uuid PRIMARY KEY,appointment_id uuid NOT NULL REFERENCES appointments(id),amount_toman bigint NOT NULL CHECK(amount_toman>0),method varchar(24) NOT NULL,status varchar(16) NOT NULL DEFAULT 'RECORDED',recorded_by varchar(160) NOT NULL,created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE IF NOT EXISTS notifications(id uuid PRIMARY KEY,title varchar(180) NOT NULL,message varchar(500) NOT NULL,entity_id uuid,created_at timestamptz NOT NULL DEFAULT now(),read_at timestamptz);
CREATE TABLE IF NOT EXISTS contact_messages(id uuid PRIMARY KEY,name varchar(160) NOT NULL,mobile varchar(24) NOT NULL,message varchar(2000) NOT NULL,status varchar(20) NOT NULL DEFAULT 'NEW',created_at timestamptz NOT NULL DEFAULT now());
ALTER TABLE clinic_settings ADD COLUMN IF NOT EXISTS phone varchar(40);
ALTER TABLE clinic_settings ADD COLUMN IF NOT EXISTS address text;
ALTER TABLE clinic_settings ADD COLUMN IF NOT EXISTS cancellation_policy text;

