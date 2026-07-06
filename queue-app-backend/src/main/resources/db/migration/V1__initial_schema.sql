CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    last_login TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS services (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    duration_minutes INTEGER NOT NULL,
    max_capacity INTEGER DEFAULT 10,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS appointment_slots (
    id BIGSERIAL PRIMARY KEY,
    service_id BIGINT NOT NULL REFERENCES services(id),
    slot_date DATE NOT NULL,
    slot_time VARCHAR(5) NOT NULL,
    max_capacity INTEGER NOT NULL,
    current_capacity INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS appointments (
    id BIGSERIAL PRIMARY KEY,
    slot_id BIGINT NOT NULL REFERENCES appointment_slots(id),
    queue_number VARCHAR(50) NOT NULL UNIQUE,
    queue_position INTEGER NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    email VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(5) NOT NULL,
    estimated_wait_time VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS operating_hours (
    id BIGSERIAL PRIMARY KEY,
    day_of_week VARCHAR(20) NOT NULL,
    is_open BOOLEAN NOT NULL DEFAULT TRUE,
    opening_time TIME,
    closing_time TIME,
    slot_duration_minutes INTEGER
);

INSERT INTO users (username, password, email, full_name, role, is_active)
VALUES ('admin', '$2a$10$IiPrb2wS4j8I3hrkQ3rxNOw0jHUaHrnxbmPqNkd/47uaXoooThXu2', 'admin@queueapp.com', 'System Admin', 'ROLE_ADMIN', true),
       ('staff1', '$2a$10$.U.DlPi1nW2RI0ROqB3h4.SFOtpKb6bNJxYzchnzBuK9rk32GrtWy', 'staff1@queueapp.com', 'Staff One', 'ROLE_STAFF', true);

INSERT INTO services (name, description, duration_minutes, max_capacity, is_active)
VALUES ('General Consultation', 'General medical consultation with a doctor', 15, 20, true),
       ('Pharmacy', 'Medication dispensing and consultation', 10, 30, true),
       ('Laboratory', 'Blood tests and other lab work', 20, 15, true),
       ('X-Ray', 'X-Ray imaging services', 25, 10, true);

INSERT INTO operating_hours (day_of_week, is_open, opening_time, closing_time, slot_duration_minutes)
VALUES ('MONDAY', true, '08:00', '17:00', 30),
       ('TUESDAY', true, '08:00', '17:00', 30),
       ('WEDNESDAY', true, '08:00', '17:00', 30),
       ('THURSDAY', true, '08:00', '17:00', 30),
       ('FRIDAY', true, '08:00', '17:00', 30),
       ('SATURDAY', true, '09:00', '13:00', 30),
       ('SUNDAY', false, NULL, NULL, NULL);
