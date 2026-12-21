CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE TABLE services(id uuid PRIMARY KEY,name varchar(160) NOT NULL,category varchar(32) NOT NULL,description text,duration_minutes int NOT NULL,price_toman bigint,active boolean NOT NULL DEFAULT true,online_booking boolean NOT NULL DEFAULT true);
CREATE TABLE specialists(id uuid PRIMARY KEY,display_name varchar(160) NOT NULL,title varchar(160),bio text,active boolean NOT NULL DEFAULT true);
CREATE TABLE specialist_services(specialist_id uuid REFERENCES specialists(id),service_id uuid REFERENCES services(id),PRIMARY KEY(specialist_id,service_id));
CREATE TABLE customers(id uuid PRIMARY KEY,first_name varchar(100) NOT NULL,last_name varchar(100) NOT NULL,mobile varchar(24) UNIQUE NOT NULL,email varchar(254));
CREATE TABLE appointments(id uuid PRIMARY KEY,customer_id uuid REFERENCES customers(id),service_id uuid REFERENCES services(id),specialist_id uuid REFERENCES specialists(id),starts_at timestamptz NOT NULL,ends_at timestamptz NOT NULL,status varchar(20) NOT NULL,duration_snapshot int NOT NULL,price_snapshot bigint,tracking_hash varchar(64) UNIQUE NOT NULL,source varchar(12) NOT NULL,version bigint NOT NULL DEFAULT 0);
ALTER TABLE appointments ADD CONSTRAINT active_appointment_no_overlap EXCLUDE USING gist(specialist_id WITH =,tstzrange(starts_at,ends_at,'[)') WITH &&) WHERE(status IN('PENDING','CONFIRMED'));
CREATE TABLE admin_users(id uuid PRIMARY KEY,username varchar(80) UNIQUE NOT NULL,password_hash varchar(100) NOT NULL,role varchar(24) NOT NULL,active boolean NOT NULL DEFAULT true);
CREATE TABLE clinic_settings(id smallint PRIMARY KEY CHECK(id=1),clinic_name varchar(160),timezone varchar(80) NOT NULL DEFAULT 'Asia/Tehran',online_booking boolean NOT NULL DEFAULT false,configured boolean NOT NULL DEFAULT false);
INSERT INTO clinic_settings(id) VALUES(1);

