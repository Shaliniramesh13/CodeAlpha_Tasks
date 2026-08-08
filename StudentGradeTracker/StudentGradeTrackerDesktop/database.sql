-- ============================================================
-- Student Grade Tracker - Database Script
-- ============================================================

DROP DATABASE IF EXISTS student_grade_tracker;
CREATE DATABASE student_grade_tracker;
USE student_grade_tracker;

-- ------------------------------------------------------------
-- Table: students
-- ------------------------------------------------------------
CREATE TABLE students (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL,
    register_no   VARCHAR(50)   NOT NULL UNIQUE,
    department    VARCHAR(100)  NOT NULL,
    subject1      DECIMAL(5,2)  NOT NULL DEFAULT 0,
    subject2      DECIMAL(5,2)  NOT NULL DEFAULT 0,
    subject3      DECIMAL(5,2)  NOT NULL DEFAULT 0,
    subject4      DECIMAL(5,2)  NOT NULL DEFAULT 0,
    subject5      DECIMAL(5,2)  NOT NULL DEFAULT 0,
    total         DECIMAL(6,2)  NOT NULL DEFAULT 0,
    average       DECIMAL(5,2)  NOT NULL DEFAULT 0,
    highest       DECIMAL(5,2)  NOT NULL DEFAULT 0,
    lowest        DECIMAL(5,2)  NOT NULL DEFAULT 0,
    percentage    DECIMAL(5,2)  NOT NULL DEFAULT 0,
    grade         VARCHAR(5)    NOT NULL DEFAULT '',
    created_date  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table: admin_users (for Admin Login / Session Management)
-- ------------------------------------------------------------
CREATE TABLE admin_users (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL
);

-- Default admin login -> username: admin | password: admin123
INSERT INTO admin_users (username, password) VALUES ('admin', 'admin123');

-- ------------------------------------------------------------
-- Sample Data
-- Subjects out of 100 each. total/average/highest/lowest/
-- percentage/grade are pre-computed the same way the DAO
-- computes them on insert, so the sample data displays
-- correctly the first time the app is opened.
-- ------------------------------------------------------------
INSERT INTO students
(name, register_no, department, subject1, subject2, subject3, subject4, subject5,
 total, average, highest, lowest, percentage, grade)
VALUES
('Arun Kumar',      'REG1001', 'Computer Science', 92, 88, 95, 90, 85, 450, 90.00, 95, 85, 90.00, 'A+'),
('Divya Sri',       'REG1002', 'Computer Science', 78, 82, 75, 80, 70, 385, 77.00, 82, 70, 77.00, 'B'),
('Karthik Raja',    'REG1003', 'Mechanical',        65, 70, 60, 68, 72, 335, 67.00, 72, 60, 67.00, 'C'),
('Meena Priya',     'REG1004', 'Electronics',       55, 48, 60, 52, 50, 265, 53.00, 60, 48, 53.00, 'D'),
('Suresh Babu',     'REG1005', 'Mechanical',        40, 35, 45, 30, 38, 188, 37.60, 45, 30, 37.60, 'Fail'),
('Priya Dharshini', 'REG1006', 'Electronics',       88, 91, 84, 89, 93, 445, 89.00, 93, 84, 89.00, 'A'),
('Vignesh M',       'REG1007', 'Computer Science', 72, 68, 75, 70, 74, 359, 71.80, 75, 68, 71.80, 'B'),
('Kavya Lakshmi',   'REG1008', 'Civil',             95, 97, 92, 98, 94, 476, 95.20, 98, 92, 95.20, 'A+');
