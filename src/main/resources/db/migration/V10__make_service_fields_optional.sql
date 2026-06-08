-- Add service field configuration to businesses
ALTER TABLE businesses
ADD COLUMN require_service_duration BOOLEAN NOT NULL DEFAULT TRUE,
ADD COLUMN require_service_price BOOLEAN NOT NULL DEFAULT TRUE;

-- Make service duration and price optional
ALTER TABLE business_services
MODIFY COLUMN duration_minutes INT NULL,
MODIFY COLUMN price DECIMAL(10,2) NULL;
