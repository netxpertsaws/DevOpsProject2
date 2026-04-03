-- NetXperts DevOps LMS Database Setup Script
-- Run this script to create the database and initial data

-- Create Database
CREATE DATABASE IF NOT EXISTS netxperts_lms
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE netxperts_lms;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    phone_number VARCHAR(20),
    role ENUM('ADMIN', 'STUDENT') NOT NULL DEFAULT 'STUDENT',
    profile_image VARCHAR(255),
    enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB;

-- Courses Table
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    thumbnail_url VARCHAR(500),
    total_projects INT DEFAULT 0,
    duration_hours INT DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_active (active)
) ENGINE=InnoDB;

-- Projects Table
CREATE TABLE IF NOT EXISTS projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    order_index INT DEFAULT 0,
    video_drive_id VARCHAR(255),
    video_url VARCHAR(500),
    ppt_drive_id VARCHAR(255),
    ppt_url VARCHAR(500),
    notes_drive_id VARCHAR(255),
    notes_url VARCHAR(500),
    short_notes TEXT,
    assignment_title VARCHAR(255),
    assignment_description TEXT,
    assignment_drive_id VARCHAR(255),
    assignment_url VARCHAR(500),
    thumbnail_url VARCHAR(500),
    duration_minutes INT DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_course_order (course_id, order_index)
) ENGINE=InnoDB;

-- Project Progress Table
CREATE TABLE IF NOT EXISTS project_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    project_id BIGINT NOT NULL,
    video_watched BOOLEAN DEFAULT FALSE,
    ppt_viewed BOOLEAN DEFAULT FALSE,
    notes_read BOOLEAN DEFAULT FALSE,
    assignment_completed BOOLEAN DEFAULT FALSE,
    video_progress_percent INT DEFAULT 0,
    completed BOOLEAN DEFAULT FALSE,
    completion_date DATETIME,
    started_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_project (student_id, project_id),
    INDEX idx_student (student_id),
    INDEX idx_completed (completed)
) ENGINE=InnoDB;

-- Certificates Table
CREATE TABLE IF NOT EXISTS certificates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    certificate_number VARCHAR(100) NOT NULL UNIQUE,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    issue_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    certificate_url VARCHAR(500),
    verification_code VARCHAR(50) UNIQUE,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_certificate_number (certificate_number),
    INDEX idx_verification_code (verification_code)
) ENGINE=InnoDB;

-- Insert Default Admin User (password: admin123)
-- The password is BCrypt encoded
INSERT INTO users (username, email, password, full_name, role, enabled)
VALUES (
    'admin',
    'pmauyooran@gmail.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsLKy5I2.0QrTLPvuq',
    'Admin User',
    'ADMIN',
    TRUE
) ON DUPLICATE KEY UPDATE username = username;

-- Sample Course (Optional - uncomment to add)
/*
INSERT INTO courses (title, description, duration_hours, total_projects, active, created_by)
SELECT 
    'DevOps Fundamentals',
    'Learn the core concepts of DevOps including CI/CD, containerization, and cloud deployment.',
    40,
    0,
    TRUE,
    id
FROM users WHERE username = 'admin'
LIMIT 1;
*/

-- Show created tables
SHOW TABLES;

-- Verify admin user
SELECT id, username, email, full_name, role, enabled FROM users WHERE role = 'ADMIN';
