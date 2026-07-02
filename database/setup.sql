-- ============================================================
--  Student Management System — Database Setup Script
--  Run this once to create the database and table.
-- ============================================================

-- Create database
CREATE DATABASE IF NOT EXISTS student_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_management;

-- Create students table
CREATE TABLE IF NOT EXISTS students (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    gender          VARCHAR(20),
    date_of_birth   DATE,
    course          VARCHAR(100),
    year            VARCHAR(20),
    address         TEXT,
    enrollment_date DATE,
    status          VARCHAR(20)  DEFAULT 'Active',
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_email  (email),
    INDEX idx_status (status),
    INDEX idx_course (course)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Optional: seed sample data ────────────────────────────────────────────────
INSERT IGNORE INTO students
    (first_name, last_name, email, phone, gender, date_of_birth,
     course, year, address, enrollment_date, status)
VALUES
    ('Alice',   'Johnson',  'alice.johnson@uni.edu',  '+1-555-0101', 'Female', '2002-03-15',
     'Computer Science',        '2nd Year', '12 Maple St, Boston',    '2023-09-01', 'Active'),
    ('Bob',     'Williams', 'bob.williams@uni.edu',   '+1-555-0102', 'Male',   '2001-07-22',
     'Software Engineering',    '3rd Year', '8 Oak Ave, Cambridge',   '2022-09-01', 'Active'),
    ('Carol',   'Davis',    'carol.davis@uni.edu',    '+1-555-0103', 'Female', '2000-11-30',
     'Data Science',            '4th Year', '5 Pine Rd, Somerville',  '2021-09-01', 'Active'),
    ('David',   'Martinez', 'david.martinez@uni.edu', '+1-555-0104', 'Male',   '1999-05-18',
     'Cyber Security',          '5th Year', '21 Elm St, Medford',     '2020-09-01', 'Graduated'),
    ('Eve',     'Garcia',   'eve.garcia@uni.edu',     '+1-555-0105', 'Female', '2003-01-09',
     'Artificial Intelligence', '1st Year', '34 Birch Ln, Waltham',   '2024-09-01', 'Active'),
    ('Frank',   'Lee',      'frank.lee@uni.edu',      '+1-555-0106', 'Male',   '2002-08-14',
     'Information Technology',  '2nd Year', '17 Cedar Blvd, Newton',  '2023-09-01', 'Inactive'),
    ('Grace',   'Wilson',   'grace.wilson@uni.edu',   '+1-555-0107', 'Female', '2001-04-25',
     'Mathematics',             '3rd Year', '9 Spruce St, Quincy',    '2022-09-01', 'Active'),
    ('Henry',   'Taylor',   'henry.taylor@uni.edu',   '+1-555-0108', 'Male',   '2000-09-03',
     'Physics',                 '4th Year', '3 Walnut Ave, Brookline', '2021-09-01', 'Graduated');

SELECT CONCAT('✅  Database ready — ', COUNT(*), ' sample students loaded.') AS status
FROM students;
