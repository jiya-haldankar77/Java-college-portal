CREATE DATABASE store;
USE store;

CREATE TABLE event (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    department VARCHAR(100),
    phone VARCHAR(20)
);

CREATE TABLE workshops (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    workshop_topic VARCHAR(200),
    email VARCHAR(100)
);

CREATE TABLE admissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150),
    course_applied VARCHAR(150),
    address VARCHAR(255)
);

CREATE TABLE finance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(50),
    semester VARCHAR(50),
    amount DECIMAL(10,2)
);

