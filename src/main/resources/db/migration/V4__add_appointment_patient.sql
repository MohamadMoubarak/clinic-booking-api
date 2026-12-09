ALTER TABLE appointments ADD COLUMN patient_id BIGINT REFERENCES users (id);

CREATE INDEX appointments_patient_id_idx ON appointments (patient_id);