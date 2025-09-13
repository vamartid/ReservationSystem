-- Time slots table
CREATE TABLE available_slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    is_reserved BOOLEAN DEFAULT FALSE
);

INSERT INTO available_slots (start_time, end_time, is_reserved) VALUES
('2024-12-29 09:00:00', '2024-12-29 10:00:00', FALSE),
('2024-12-29 10:00:00', '2024-12-29 11:00:00', FALSE),
('2024-12-29 11:00:00', '2024-12-29 12:00:00', FALSE),
('2024-12-29 12:00:00', '2024-12-29 13:00:00', FALSE),
('2024-12-29 13:00:00', '2024-12-29 14:00:00', FALSE),
('2024-12-29 14:00:00', '2024-12-29 15:00:00', FALSE),
('2024-12-29 15:00:00', '2024-12-29 16:00:00', FALSE),
('2024-12-29 16:00:00', '2024-12-29 17:00:00', FALSE),
('2024-12-30 09:00:00', '2024-12-30 10:00:00', FALSE),
('2024-12-30 10:00:00', '2024-12-30 11:00:00', FALSE);

-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (username, email, password) VALUES 
('user1', 'johndoe@example.com', 'hashed_password_123'),
('user2', 'janedoe@example.com', 'hashed_password_456'),
('user3', 'user123@example.com', 'hashed_password_789');

-- Reservations table
CREATE TABLE reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    reserved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_slot FOREIGN KEY (slot_id) REFERENCES available_slots(id) ON DELETE CASCADE,
    CONSTRAINT uq_slot UNIQUE (slot_id) -- ensures a slot is reserved only once
);

-- Indexes for optimization
CREATE INDEX idx_res_user ON reservations(user_id);
CREATE INDEX idx_res_slot ON reservations(slot_id);

-- Extra index for availability checks
CREATE INDEX idx_avail_is_reserved_start ON available_slots(is_reserved, start_time);
