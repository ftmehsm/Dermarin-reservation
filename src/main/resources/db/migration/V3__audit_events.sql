CREATE TABLE IF NOT EXISTS audit_events(id uuid PRIMARY KEY,actor varchar(160) NOT NULL,action varchar(100) NOT NULL,entity_type varchar(60) NOT NULL,entity_id uuid,created_at timestamptz NOT NULL DEFAULT now());

