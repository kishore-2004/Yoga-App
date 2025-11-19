-- Database Security Setup
-- Create dedicated user with least privileges for yoga attendance app

-- Create dedicated database user
CREATE USER 'yoga_app_user'@'localhost' IDENTIFIED BY 'YogaApp2024!@#$';

-- Grant only necessary privileges on yoga_attendance database
GRANT SELECT, INSERT, UPDATE ON yoga_attendance.users TO 'yoga_app_user'@'localhost';
GRANT SELECT, INSERT, UPDATE ON yoga_attendance.attendance TO 'yoga_app_user'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON yoga_attendance.password_reset_tokens TO 'yoga_app_user'@'localhost';

-- Remove DELETE privilege on users table for security
-- Users should be deactivated, not deleted

-- Flush privileges to apply changes
FLUSH PRIVILEGES;

-- Show granted privileges (for verification)
SHOW GRANTS FOR 'yoga_app_user'@'localhost';