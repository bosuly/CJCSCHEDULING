-- ============================================================
-- Scheduling System Database Setup
-- Run this script in MySQL Workbench or command line to create
-- the database and tables.
-- ============================================================

CREATE DATABASE IF NOT EXISTS schedulingsys;
USE schedulingsys;

-- ======================== ADMIN USERS ========================
CREATE TABLE IF NOT EXISTS admin_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ======================== TEACHER SCHEDULES (v2) ========================
CREATE TABLE IF NOT EXISTS schedule2(
    id INT AUTO_INCREMENT PRIMARY KEY,
    teacher_name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    course VARCHAR(100) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    room_name VARCHAR(50) NOT NULL,
    day_of_week VARCHAR(20) NOT NULL,
    time_range VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ======================== STUDENT USERS ========================
CREATE TABLE IF NOT EXISTS student_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
