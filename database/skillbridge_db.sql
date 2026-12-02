-- ============================================================================
-- SkillBridge System - Student Skill Exchange Platform
-- Complete MySQL / MariaDB Database Script (phpMyAdmin Compatible)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `skillbridge_db`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `skillbridge_db`;

-- ----------------------------------------------------------------------------
-- Table 1: students
-- Stores registered student profiles and BCrypt-hashed passwords.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `students` (
  `student_id` INT NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(150) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `course` VARCHAR(100) DEFAULT NULL,
  `semester` INT DEFAULT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `uk_students_email` (`email`),
  KEY `idx_students_course_sem` (`course`, `semester`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 2: skills
-- Stores skills students can TEACH or want to LEARN.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `skills` (
  `skill_id` INT NOT NULL AUTO_INCREMENT,
  `student_id` INT NOT NULL,
  `skill_name` VARCHAR(100) NOT NULL,
  `skill_type` ENUM('TEACH', 'LEARN') NOT NULL,
  `description` TEXT,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`skill_id`),
  KEY `idx_skills_student` (`student_id`),
  KEY `idx_skills_type` (`skill_type`),
  KEY `idx_skills_name` (`skill_name`),
  CONSTRAINT `fk_skills_student`
    FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 3: exchange_requests
-- Stores peer-to-peer skill exchange requests and their statuses.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `exchange_requests` (
  `request_id` INT NOT NULL AUTO_INCREMENT,
  `requester_id` INT NOT NULL,
  `receiver_id` INT NOT NULL,
  `skill_id` INT NOT NULL,
  `message` TEXT,
  `status` ENUM('PENDING', 'ACCEPTED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`request_id`),
  KEY `idx_req_requester` (`requester_id`),
  KEY `idx_req_receiver` (`receiver_id`),
  KEY `idx_req_skill` (`skill_id`),
  KEY `idx_req_status` (`status`),
  CONSTRAINT `fk_req_requester`
    FOREIGN KEY (`requester_id`) REFERENCES `students` (`student_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT `fk_req_receiver`
    FOREIGN KEY (`receiver_id`) REFERENCES `students` (`student_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT `fk_req_skill`
    FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 4: admins
-- Dedicated role-based administrator accounts for the Java Swing Admin App.
-- Ordinary student accounts in `students` never receive admin privileges.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `admins` (
  `admin_id` INT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `full_name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(150) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `role` VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`admin_id`),
  UNIQUE KEY `uk_admins_username` (`username`),
  UNIQUE KEY `uk_admins_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Seed Data (BCrypt hashed passwords)
-- Default Admin Login : username = admin | password = Admin@123
-- Demo Student Logins : password = Student@123
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO `admins` (`admin_id`, `username`, `full_name`, `email`, `password_hash`, `role`) VALUES
(1, 'admin', 'SkillBridge Administrator', 'admin@skillbridge.edu', '$2a$10$TfQ8a54qGRQjwO1O9DXXruOsQx3jDseCE26Iu06/qULCefO2YbQGm', 'ADMIN');

INSERT IGNORE INTO `students` (`student_id`, `full_name`, `email`, `password_hash`, `course`, `semester`) VALUES
(1, 'Aarav Sharma', 'aarav.sharma@college.edu', '$2a$10$TK.qdmBwMJXDNZK/9FxdjO4wJEwJjPLkvyIYGs77O0Wk8c8hzqGTW', 'B.Tech CSE', 5),
(2, 'Priya Nair', 'priya.nair@college.edu', '$2a$10$TK.qdmBwMJXDNZK/9FxdjO4wJEwJjPLkvyIYGs77O0Wk8c8hzqGTW', 'B.Tech CSE', 4),
(3, 'Rohan Patel', 'rohan.patel@college.edu', '$2a$10$TK.qdmBwMJXDNZK/9FxdjO4wJEwJjPLkvyIYGs77O0Wk8c8hzqGTW', 'B.Tech IT', 6),
(4, 'Ananya Verma', 'ananya.verma@college.edu', '$2a$10$TK.qdmBwMJXDNZK/9FxdjO4wJEwJjPLkvyIYGs77O0Wk8c8hzqGTW', 'B.Tech AI & DS', 3),
(5, 'Kabir Singh', 'kabir.singh@college.edu', '$2a$10$TK.qdmBwMJXDNZK/9FxdjO4wJEwJjPLkvyIYGs77O0Wk8c8hzqGTW', 'B.Tech CSE', 6);

INSERT IGNORE INTO `skills` (`skill_id`, `student_id`, `skill_name`, `skill_type`, `description`) VALUES
(1, 1, 'Core Java & OOP', 'TEACH', 'Hands-on tutoring in Java 17, Collections, Exception Handling, and JDBC database connectivity.'),
(2, 1, 'React & Modern UI', 'LEARN', 'Looking for a peer to guide me through React components, hooks, and REST API integration.'),
(3, 2, 'SQL & Database Design', 'TEACH', 'ER modeling, normalization, joins, indexes, and writing clean MySQL queries for projects.'),
(4, 2, 'Java Servlets & JSP', 'LEARN', 'Want to build MVC web applications using Servlets, JSP, and Apache Tomcat.'),
(5, 3, 'Spring Boot & REST APIs', 'TEACH', 'Building production-style backend APIs, DTOs, validation, and Postman testing.'),
(6, 3, 'UI/UX Design in Figma', 'LEARN', 'Interested in wireframing, color hierarchy, and responsive component systems.'),
(7, 4, 'Python for Data Science', 'TEACH', 'NumPy, Pandas, data cleaning, and exploratory visualization with Matplotlib.'),
(8, 4, 'Data Structures & Algorithms', 'LEARN', 'Practicing recursion, trees, graphs, and dynamic programming for campus placements.'),
(9, 5, 'UI/UX Design & Bootstrap 5', 'TEACH', 'Designing responsive dashboards, clean layouts, and accessible web components.'),
(10, 5, 'Cloud & Git Workflow', 'LEARN', 'Want to master branching, pull requests, and deploying web apps smoothly.');

INSERT IGNORE INTO `exchange_requests` (`request_id`, `requester_id`, `receiver_id`, `skill_id`, `message`, `status`) VALUES
(1, 2, 1, 1, 'Hi Aarav! I am working on my Java mini-project and would love help with JDBC and Servlets. Happy to teach you SQL in return!', 'ACCEPTED'),
(2, 4, 1, 1, 'Hello Aarav, can we schedule a 45-minute peer session on OOP and Java Collections this weekend?', 'PENDING'),
(3, 1, 3, 5, 'Hey Rohan! Could you walk me through Spring Boot REST controllers after our Java lab?', 'PENDING'),
(4, 3, 5, 9, 'Hi Kabir, I really liked your dashboard UI work. Would you be open to a Figma/Bootstrap swap for Spring Boot?', 'ACCEPTED'),
(5, 5, 4, 7, 'Hi Ananya, I want to start Python Data Science basics—let me know if Thursday evening works.', 'REJECTED');
