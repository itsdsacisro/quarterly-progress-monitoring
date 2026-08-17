-- SQL Script to Clean Up Database for One-to-One Mapping Fix
-- Run this if you encounter issues with existing data
-- IMPORTANT: Backup your database before running this script!

USE qpr;

-- Step 1: Show current state
SELECT 'Users without profiles:' as message;
SELECT u.username 
FROM user u 
LEFT JOIN user_profile up ON u.username = up.username 
WHERE up.username IS NULL;

SELECT 'Profiles without users (orphaned):' as message;
SELECT up.username 
FROM user_profile up 
LEFT JOIN user u ON up.username = u.username 
WHERE u.username IS NULL;

-- Step 2: Clean up orphaned profiles (if any)
DELETE FROM user_profile 
WHERE username NOT IN (SELECT username FROM user);

-- Step 3: Drop existing foreign keys if they exist
-- Note: Adjust FK name based on your actual constraint name
SET @fk_exists = (SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS 
                  WHERE CONSTRAINT_SCHEMA = 'qpr' 
                  AND TABLE_NAME = 'user_profile' 
                  AND CONSTRAINT_TYPE = 'FOREIGN KEY'
                  AND CONSTRAINT_NAME LIKE '%user%');

SET @sql = IF(@fk_exists > 0, 
              'ALTER TABLE user_profile DROP FOREIGN KEY (SELECT CONSTRAINT_NAME FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = "qpr" AND TABLE_NAME = "user_profile" AND CONSTRAINT_TYPE = "FOREIGN KEY" AND CONSTRAINT_NAME LIKE "%user%" LIMIT 1)', 
              'SELECT "No FK to drop" as message');

-- Step 4: Verify data integrity
SELECT 'Checking data integrity:' as message;
SELECT COUNT(*) as user_count FROM user;
SELECT COUNT(*) as profile_count FROM user_profile;
SELECT COUNT(*) as matching_pairs 
FROM user u 
INNER JOIN user_profile up ON u.username = up.username;

-- Step 5: If you want to completely reset (CAUTION: This deletes ALL data!)
-- Uncomment the following lines only if you want to start fresh

-- DELETE FROM comment;
-- DELETE FROM quarterly_progress;
-- DELETE FROM user_authority;
-- DELETE FROM user_profile;
-- DELETE FROM user;
-- DELETE FROM authority;
-- DELETE FROM designation_authority;

SELECT 'Cleanup complete! Restart the application to reinitialize data.' as message;
