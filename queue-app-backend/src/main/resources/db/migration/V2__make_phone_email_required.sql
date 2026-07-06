UPDATE appointments SET phone_number = '0000000000' WHERE phone_number IS NULL;
UPDATE appointments SET email = 'unknown@queueapp.com' WHERE email IS NULL;

ALTER TABLE appointments ALTER COLUMN phone_number SET NOT NULL;
ALTER TABLE appointments ALTER COLUMN email SET NOT NULL;

ALTER TABLE appointments ADD COLUMN IF NOT EXISTS reminder_sent BOOLEAN NOT NULL DEFAULT FALSE;
