-- Add configuration columns to businesses table
ALTER TABLE businesses
ADD COLUMN enable_staff_selection BOOLEAN NOT NULL DEFAULT false,
ADD COLUMN slot_duration_minutes INT NOT NULL DEFAULT 30;

-- Create staff_members table
CREATE TABLE staff_members (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(180),
    phone VARCHAR(30),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_staff_business FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    INDEX idx_staff_business (business_id),
    INDEX idx_staff_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add staff_member_id to appointments table (optional)
ALTER TABLE appointments
ADD COLUMN staff_member_id BIGINT,
ADD CONSTRAINT fk_appointment_staff FOREIGN KEY (staff_member_id) REFERENCES staff_members(id) ON DELETE SET NULL;

CREATE INDEX idx_appointment_staff ON appointments(staff_member_id);
