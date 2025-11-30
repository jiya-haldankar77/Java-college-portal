-- Create Database
CREATE DATABASE registration;

USE registration;

-- Student Table
CREATE TABLE student (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(150),
    password VARCHAR(100)
);

-- Insert Student Records
INSERT INTO student (name, email, password) VALUES
('Jiya', 'jiya@gmail.com', 'jiya123'),
('Sana', 'sana@gmail.com', 'sana123'),
('Pratiksha', 'pratiksha@gmail.com', 'pratiksha123'),
('Anchal', 'anchal@gmail.com', 'anchal123'),
('Skyla', 'skyla@gmail.com', 'skyla123'),
('Sravani', 'sravani@gmail.com', 'sravani123');

---------------------------------------------------

-- Admin Table
CREATE TABLE admin (
    admin_id VARCHAR(100) PRIMARY KEY,
    password VARCHAR(100)
);

-- Insert Admin Records
INSERT INTO admin (admin_id, password) VALUES
('Cynara', 'java123'),
('admin', 'pcce123');
SELECT * FROM student;
SELECT * FROM admin;
