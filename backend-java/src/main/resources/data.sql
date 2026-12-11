-- Insert default admin user
INSERT INTO admins (name, email, phone, username, password, role, status, created_date) VALUES
('System Admin', 'admin@studentcrm.com', '1234567890', 'admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', 'Active', CURRENT_TIMESTAMP);

-- Password is 'password' encoded with BCrypt

-- Insert sample counselors
INSERT INTO counselors (name, email, phone, username, password, role, status, assigned_leads_count, created_date) VALUES
('John Counselor', 'john@studentcrm.com', '9876543210', 'john', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'counselor', 'Active', 0, CURRENT_TIMESTAMP),
('Jane Counselor', 'jane@studentcrm.com', '9876543211', 'jane', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'counselor', 'Active', 0, CURRENT_TIMESTAMP);

-- Insert sample leads
INSERT INTO leads (student_name, phone, email, course, source, status, stage, created_date) VALUES
('Rahul Sharma', '9876543212', 'rahul@email.com', 'Java Full Stack', 'Website', 'New', 'Open', CURRENT_TIMESTAMP),
('Priya Singh', '9876543213', 'priya@email.com', 'Python Development', 'Meta', 'New', 'Open', CURRENT_TIMESTAMP),
('Amit Kumar', '9876543214', 'amit@email.com', 'Web Development', 'Google', 'Called', 'CNR', CURRENT_TIMESTAMP);

-- Insert sample courses
INSERT INTO leads_list (name, source, description, created_date) VALUES
('Java Full Stack', 'Website', 'Complete Java development course', CURRENT_TIMESTAMP),
('Python Development', 'Meta', 'Python programming course', CURRENT_TIMESTAMP),
('Web Development', 'Google', 'Full stack web development', CURRENT_TIMESTAMP);