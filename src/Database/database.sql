-- ============================================================
-- Database: token_system


DROP DATABASE IF EXISTS token_system;
CREATE DATABASE token_system;
USE token_system;

-- ===================== ROLES =====================
CREATE TABLE roles (
                       role_id INT PRIMARY KEY AUTO_INCREMENT,
                       role_name VARCHAR(50) UNIQUE NOT NULL
);

INSERT INTO roles (role_name) VALUES
                                  ('Administrator'),
                                  ('Supervisor'),
                                  ('CounterStaff');

-- ===================== COUNTERS =====================
CREATE TABLE counters (
                          counter_id INT PRIMARY KEY AUTO_INCREMENT,
                          counter_name VARCHAR(50) NOT NULL,
                          is_active BOOLEAN DEFAULT TRUE,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO counters (counter_name, is_active) VALUES
                                                     ('Counter 1 - New Accounts', TRUE),
                                                     ('Counter 2 - Cash', TRUE),
                                                     ('Counter 3 - Complaints', TRUE),
                                                     ('Counter 4 - General', TRUE),
                                                     ('Counter 5 - Premium', TRUE);

-- ===================== USERS =====================
CREATE TABLE users (
                       user_id INT PRIMARY KEY AUTO_INCREMENT,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       full_name VARCHAR(100) NOT NULL,
                       role_id INT NOT NULL,
                       assigned_counter_id INT NULL,          -- NULL for Admin/Supervisor
                       is_active BOOLEAN DEFAULT TRUE,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       last_login TIMESTAMP NULL,
                       failed_attempts INT DEFAULT 0,
                       locked_until TIMESTAMP NULL,
                       FOREIGN KEY (role_id) REFERENCES roles(role_id),
                       FOREIGN KEY (assigned_counter_id) REFERENCES counters(counter_id)
);

INSERT INTO users (username, password_hash, full_name, role_id, assigned_counter_id, is_active) VALUES
                                                                                                    ('admin', SHA2('Admin@123', 256), 'System Administrator', 1, NULL, TRUE),
                                                                                                    ('staff1', SHA2('Staff@123', 256), 'John Doe', 3, 1, TRUE),
                                                                                                    ('staff2', SHA2('Staff@123', 256), 'Jane Smith', 3, 2, TRUE),
                                                                                                    ('supervisor', SHA2('Super@123', 256), 'Alice Johnson', 2, NULL, TRUE);

-- ===================== SERVICE TYPES =====================
CREATE TABLE service_types (
                               service_id INT PRIMARY KEY AUTO_INCREMENT,
                               service_code VARCHAR(10) UNIQUE NOT NULL,
                               service_name VARCHAR(50) NOT NULL,
                               is_active BOOLEAN DEFAULT TRUE,
                               is_suspended BOOLEAN DEFAULT FALSE,   -- ← NEW column for queue suspension
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO service_types (service_code, service_name, is_active, is_suspended) VALUES
                                                                                    ('NA', 'New Account', TRUE, FALSE),
                                                                                    ('CD', 'Cash Deposit', TRUE, FALSE),
                                                                                    ('CW', 'Cash Withdrawal', TRUE, FALSE),
                                                                                    ('CO', 'Complaint', TRUE, FALSE),
                                                                                    ('GI', 'General Inquiry', TRUE, FALSE);

-- ===================== TOKENS =====================
CREATE TABLE tokens (
                        token_id INT PRIMARY KEY AUTO_INCREMENT,
                        token_number VARCHAR(30) UNIQUE NOT NULL,
                        service_id INT NOT NULL,
                        status ENUM('Waiting', 'Called', 'Completed', 'Cancelled', 'NoShow') DEFAULT 'Waiting',
                        priority ENUM('Normal', 'Priority', 'Emergency', 'SeniorCitizen', 'Disabled') DEFAULT 'Normal',
                        counter_id INT NULL,
                        customer_name VARCHAR(100),
                        contact VARCHAR(50),
                        notes TEXT,
                        generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        called_at TIMESTAMP NULL,
                        completed_at TIMESTAMP NULL,
                        FOREIGN KEY (service_id) REFERENCES service_types(service_id),
                        FOREIGN KEY (counter_id) REFERENCES counters(counter_id)
);

-- ===================== QUEUE =====================
CREATE TABLE queue (
                       queue_id INT PRIMARY KEY AUTO_INCREMENT,
                       token_id INT NOT NULL,
                       service_id INT NOT NULL,
                       position INT NOT NULL,
                       estimated_wait_time INT DEFAULT 0,
                       enqueued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       FOREIGN KEY (token_id) REFERENCES tokens(token_id) ON DELETE CASCADE,
                       FOREIGN KEY (service_id) REFERENCES service_types(service_id)
);

-- ===================== AUDIT LOGS =====================
CREATE TABLE audit_logs (
                            log_id INT PRIMARY KEY AUTO_INCREMENT,
                            user_id INT NULL,
                            action VARCHAR(100) NOT NULL,
                            description TEXT,
                            ip_address VARCHAR(45),
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- ===================== REPORTS =====================
CREATE TABLE reports (
                         report_id INT PRIMARY KEY AUTO_INCREMENT,
                         report_name VARCHAR(100) NOT NULL,
                         report_type VARCHAR(50) NOT NULL,
                         generated_by INT NOT NULL,
                         file_path VARCHAR(255),
                         generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (generated_by) REFERENCES users(user_id)
);

-- ===================== ARCHIVE TOKENS =====================
CREATE TABLE archive_tokens (
                                archive_id INT PRIMARY KEY AUTO_INCREMENT,
                                token_id INT,
                                token_number VARCHAR(30),
                                service_id INT,
                                status VARCHAR(20),
                                priority VARCHAR(20),
                                counter_id INT,
                                customer_name VARCHAR(100),
                                generated_at TIMESTAMP,
                                completed_at TIMESTAMP,
                                archived_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);