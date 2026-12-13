-- Fresh MySQL instance only. Run in batch mode without --force.
CREATE DATABASE users_auth CHARACTER SET utf8mb4;

CREATE DATABASE univ_erp CHARACTER SET utf8mb4;

USE users_auth;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    role ENUM('Student','Instructor','Admin') NOT NULL,
    password_hash VARCHAR(200) NOT NULL,
    status VARCHAR(20) DEFAULT 'active',
    last_login TIMESTAMP NULL
) ENGINE=InnoDB;

USE univ_erp;

CREATE TABLE students (
    user_id INT PRIMARY KEY,
    roll_no VARCHAR(50) UNIQUE NOT NULL,
    program VARCHAR(100),
    year INT,
    FOREIGN KEY (user_id) REFERENCES users_auth.users(user_id)
) ENGINE=InnoDB;

CREATE TABLE instructors (
    user_id INT PRIMARY KEY,
    department VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES users_auth.users(user_id)
) ENGINE=InnoDB;

CREATE TABLE courses (
    course_id VARCHAR(10) PRIMARY KEY,
    code VARCHAR(10) UNIQUE NOT NULL,
    title VARCHAR(200) NOT NULL,
    credits INT NOT NULL,
    capacity INT DEFAULT 0,
    instructor_name VARCHAR(200)
) ENGINE=InnoDB;

CREATE TABLE sections (
    section_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id VARCHAR(10) NOT NULL,
    instructor_id INT,
    day_time VARCHAR(100),
    room VARCHAR(100),
    capacity INT,
    semester VARCHAR(20),
    year INT,
    FOREIGN KEY (course_id) REFERENCES courses(course_id),
    FOREIGN KEY (instructor_id) REFERENCES instructors(user_id)
) ENGINE=InnoDB;

CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    section_id INT NOT NULL,
    status VARCHAR(20) DEFAULT 'Enrolled',
    UNIQUE (student_id, section_id),
    FOREIGN KEY (student_id) REFERENCES students(user_id),
    FOREIGN KEY (section_id) REFERENCES sections(section_id)
) ENGINE=InnoDB;

CREATE TABLE grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    component VARCHAR(50) NOT NULL,
    score DOUBLE DEFAULT 0,
    final_grade VARCHAR(10),
    UNIQUE (enrollment_id, component),
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
) ENGINE=InnoDB;

CREATE TABLE settings (
    key_name VARCHAR(100) PRIMARY KEY,
    value VARCHAR(100)
) ENGINE=InnoDB;


START TRANSACTION;

USE users_auth;

INSERT INTO users (user_id, username, role, password_hash, status)
VALUES
(1, 'admin1', 'Admin', '$2a$12$velBYOanWoA1sa/.pvEQtOs0/Na5YSFcBevndZcnGxDzrVpc8HVvq', 'active'),
(2, 'inst1',  'Instructor', '$2a$12$GRl4AHpnbRoQH8K6J4k2Sef.XMw0nZrWjwpW.YSrxHofESRm4iUKq', 'active'),
(3, 'stud1',  'Student', '$2a$12$7Mv3HzwkYhch4ugSADKgIeG7S5wE.mJ7qHMtFUFDAreBeJbB7lxNu', 'active'),
(4, 'stud2',  'Student', '$2a$12$OkskINvQ5/li9GNgm3asL.3fU9Hb0n/FqchKvlP1JnEI20.P7NyKK', 'active');

USE univ_erp;

INSERT INTO settings (key_name, value) VALUES ('maintenance_mode', 'false');

INSERT INTO instructors (user_id, department)
VALUES (2, 'Computer Science');

INSERT INTO students (user_id, roll_no, program, year) VALUES
(3, '2025S001', 'B.Tech CSE', 2025),
(4, '2025S002', 'B.Tech CSE', 2025);

INSERT INTO courses (course_id, code, title, credits, capacity, instructor_name)
VALUES
('CS101', 'CS101', 'Introduction to Programming', 4, 30, 'Dr. Sharma'),
('CS102', 'CS102', 'Data Structures', 4, 30, 'Dr. Sharma'),
('CS201', 'CS201', 'Algorithms', 4, 30, 'Dr. Sharma'),
('CS202', 'CS202', 'Computer Organization', 3, 30, 'Dr. Sharma'),
('CS203', 'CS203', 'Operating Systems', 4, 30, 'Dr. Sharma'),
('CS204', 'CS204', 'Database Systems', 4, 30, 'Dr. Sharma'),
('CS205', 'CS205', 'Theory of Computation', 3, 30, 'Dr. Sharma'),
('CS301', 'CS301', 'Machine Learning', 4, 30, 'Dr. Sharma'),
('CS302', 'CS302', 'Computer Networks', 4, 30, 'Dr. Sharma'),
('CS303', 'CS303', 'Software Engineering', 3, 30, 'Dr. Sharma');

INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year)
VALUES
('CS101', 2, 'Mon 10:00-12:00', 'A-101', 30, 'Monsoon', 2025),
('CS102', 2, 'Tue 14:00-16:00', 'A-102', 30, 'Monsoon', 2025),
('CS201', 2, 'Wed 09:00-11:00', 'A-103', 30, 'Monsoon', 2025),
('CS202', 2, 'Thu 11:00-13:00', 'A-104', 30, 'Monsoon', 2025),
('CS203', 2, 'Fri 10:00-12:00', 'A-105', 30, 'Monsoon', 2025),
('CS204', 2, 'Mon 14:00-16:00', 'A-106', 30, 'Monsoon', 2025),
('CS205', 2, 'Tue 09:00-11:00', 'A-107', 30, 'Monsoon', 2025),
('CS301', 2, 'Wed 14:00-16:00', 'A-108', 30, 'Monsoon', 2025),
('CS302', 2, 'Thu 09:00-11:00', 'A-109', 30, 'Monsoon', 2025),
('CS303', 2, 'Fri 14:00-16:00', 'A-110', 30, 'Monsoon', 2025);

INSERT INTO enrollments (student_id, section_id)
SELECT 3, section_id FROM sections WHERE course_id = 'CS101';

INSERT INTO grades (enrollment_id, component, score)
SELECT enrollment_id, 'QUIZ', 8 FROM enrollments WHERE student_id = 3;

COMMIT;


USE univ_erp;

SELECT (SELECT COUNT(*) FROM users_auth.users) AS users,
       (SELECT COUNT(*) FROM courses) AS courses,
       (SELECT COUNT(*) FROM sections s JOIN courses c ON c.course_id = s.course_id) AS matched_sections,
       (SELECT COUNT(*) FROM students) AS students,
       (SELECT COUNT(*) FROM instructors) AS instructors;

SELECT u.username, c.code, g.component, g.score
FROM users_auth.users u
JOIN enrollments e ON e.student_id = u.user_id
JOIN sections s ON s.section_id = e.section_id
JOIN courses c ON c.course_id = s.course_id
JOIN grades g ON g.enrollment_id = e.enrollment_id;

SELECT value AS maintenance_mode FROM settings WHERE key_name = 'maintenance_mode';
