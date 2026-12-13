-- Apply once after the original demo on the same MySQL instance.
USE univ_erp;
DROP PROCEDURE IF EXISTS install_universityerp_demo_expansion_v1;
DELIMITER $$
CREATE PROCEDURE install_universityerp_demo_expansion_v1()
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;
    START TRANSACTION;
    INSERT INTO users_auth.users (username, role, password_hash) VALUES
        ('inst_math', 'Instructor', '$2a$12$/3Admpa59iFVJuYF2xogpOjU1p6GEf9JRa1gagjxS7u24hQmkcWOy'),
        ('inst_design', 'Instructor', '$2a$12$ue8zEt71GAJfzAnjaC11FuiHS6n9NHItq5mZvr8p9h5KhSX1KV7jK'),
        ('inst_ece', 'Instructor', '$2a$12$e4r333leJu4oD6c4Qi2tuu2vMo73x/57Fb298RnUKNkq9mbLGBycy'),
        ('stud3', 'Student', '$2a$12$xNmhyUmqOTkfd7zEE1AukuOgXT0lphomzRQ/DBtuEtQJzVRNgHAV.'),
        ('stud4', 'Student', '$2a$12$E30Y11fmyTCtGJuj87X8puD97TDlbtsO9Zb2HvjQvmXcl8cnCcilm'),
        ('stud5', 'Student', '$2a$12$A1ALu4b73fi8z2O2TmJx3e.la0UXkLB87xL2Vb0aQC/eU6fmRBAAW'),
        ('stud6', 'Student', '$2a$12$ysPOOcXi6tfRn/5et27Dwun.j2xHOtDqwH2PCrKcm5sW.VLWv9P2e'),
        ('stud7', 'Student', '$2a$12$OECYk.OVtN2ZsjP9yh.0WebFKg6c7YrzIGrmFJGeZvo2hU3f3VBbG'),
        ('stud8', 'Student', '$2a$12$sCZqQgmjtMX0qX2LJnL26O/j5bnYyFbO48n0gu1b/YyjfUtUnEqKC');

    INSERT INTO instructors (user_id, department) VALUES
        ((SELECT user_id FROM users_auth.users WHERE username = 'inst_math'), 'Mathematics'),
        ((SELECT user_id FROM users_auth.users WHERE username = 'inst_design'), 'Design'),
        ((SELECT user_id FROM users_auth.users WHERE username = 'inst_ece'), 'Electronics');

    INSERT INTO students (user_id, roll_no, program, year) VALUES
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud3'), 'DEMO26-003', 'Mathematics', 2026),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud4'), 'DEMO26-004', 'ECE', 2026),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud5'), 'DEMO26-005', 'Design', 2026),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud6'), 'DEMO26-006', 'Mathematics', 2026),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud7'), 'DEMO26-007', 'ECE', 2026),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud8'), 'DEMO26-008', 'Design', 2026);

    INSERT INTO courses (course_id, code, title, credits, capacity, instructor_name) VALUES
        ('MA201', 'MA201', 'Probability and Statistics', 4, 40, 'Dr. Iyer'),
        ('MA220', 'MA220', 'Applied Linear Algebra', 4, 25, 'Dr. Iyer'),
        ('DES210', 'DES210', 'Interaction Design Studio', 3, 12, 'Prof. Das'),
        ('DES240', 'DES240', 'Usability Lab', 2, 3, 'Prof. Das'),
        ('EC210', 'EC210', 'Digital Systems', 4, 24, 'Dr. Sen'),
        ('EC230', 'EC230', 'Signals and Systems', 4, 28, 'Dr. Sen');

    INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) VALUES
        ('MA201', (SELECT user_id FROM users_auth.users WHERE username = 'inst_math'), 'Tue 09:00-10:30', 'B-201', 20, 'Monsoon', 2026),
        ('MA201', (SELECT user_id FROM users_auth.users WHERE username = 'inst_math'), 'Thu 14:00-15:30', 'B-202', 20, 'Monsoon', 2026),
        ('MA220', (SELECT user_id FROM users_auth.users WHERE username = 'inst_math'), 'Wed 13:00-14:30', 'B-203', 25, 'Monsoon', 2026),
        ('DES210', (SELECT user_id FROM users_auth.users WHERE username = 'inst_design'), 'Fri 13:00-15:00', 'Design-1', 12, 'Monsoon', 2026),
        ('DES240', (SELECT user_id FROM users_auth.users WHERE username = 'inst_design'), 'Mon 14:00-16:00', 'UX-Lab', 3, 'Monsoon', 2026),
        ('EC210', (SELECT user_id FROM users_auth.users WHERE username = 'inst_ece'), 'Thu 10:00-12:00', 'ECE-1', 24, 'Monsoon', 2026),
        ('EC230', (SELECT user_id FROM users_auth.users WHERE username = 'inst_ece'), 'Fri 09:00-10:30', 'ECE-2', 28, 'Monsoon', 2026);

    INSERT INTO enrollments (student_id, section_id) VALUES
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud1'), (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud1'), (SELECT section_id FROM sections WHERE course_id = 'DES210' AND room = 'Design-1' AND day_time = 'Fri 13:00-15:00')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud2'), (SELECT section_id FROM sections WHERE course_id = 'MA220' AND room = 'B-203' AND day_time = 'Wed 13:00-14:30')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud3'), (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud4'), (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud5'), (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-202' AND day_time = 'Thu 14:00-15:30')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud6'), (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-202' AND day_time = 'Thu 14:00-15:30')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud7'), (SELECT section_id FROM sections WHERE course_id = 'MA220' AND room = 'B-203' AND day_time = 'Wed 13:00-14:30')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud8'), (SELECT section_id FROM sections WHERE course_id = 'DES210' AND room = 'Design-1' AND day_time = 'Fri 13:00-15:00')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud3'), (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud5'), (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud8'), (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud4'), (SELECT section_id FROM sections WHERE course_id = 'EC210' AND room = 'ECE-1' AND day_time = 'Thu 10:00-12:00')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud6'), (SELECT section_id FROM sections WHERE course_id = 'EC210' AND room = 'ECE-1' AND day_time = 'Thu 10:00-12:00')),
        ((SELECT user_id FROM users_auth.users WHERE username = 'stud7'), (SELECT section_id FROM sections WHERE course_id = 'EC230' AND room = 'ECE-2' AND day_time = 'Fri 09:00-10:30'));

    INSERT INTO grades (enrollment_id, component, score, final_grade) VALUES
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud1') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'QUIZ', 9, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud1') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'ASSIGNMENT', 18, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud1') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'MIDSEM', 24, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud1') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'ENDSEM', 33, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud1') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'FINAL', 0, 'A'),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud3') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'QUIZ', 7, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud3') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'ASSIGNMENT', 16, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud3') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'MIDSEM', 22, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud3') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'ENDSEM', 28, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud3') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'FINAL', 0, 'B'),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud4') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-201' AND day_time = 'Tue 09:00-10:30')), 'QUIZ', 0, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud5') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA201' AND room = 'B-202' AND day_time = 'Thu 14:00-15:30')), 'QUIZ', 8, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud2') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA220' AND room = 'B-203' AND day_time = 'Wed 13:00-14:30')), 'QUIZ', 8, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud2') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'MA220' AND room = 'B-203' AND day_time = 'Wed 13:00-14:30')), 'ASSIGNMENT', 17, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud1') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'DES210' AND room = 'Design-1' AND day_time = 'Fri 13:00-15:00')), 'QUIZ', 10, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud1') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'DES210' AND room = 'Design-1' AND day_time = 'Fri 13:00-15:00')), 'ASSIGNMENT', 19, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud8') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')), 'QUIZ', 9, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud8') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')), 'ASSIGNMENT', 19, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud8') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')), 'MIDSEM', 28, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud8') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')), 'ENDSEM', 36, NULL),
        ((SELECT enrollment_id FROM enrollments WHERE student_id = (SELECT user_id FROM users_auth.users WHERE username = 'stud8') AND section_id = (SELECT section_id FROM sections WHERE course_id = 'DES240' AND room = 'UX-Lab' AND day_time = 'Mon 14:00-16:00')), 'FINAL', 0, 'A+');
    COMMIT;
END$$
DELIMITER ;
CALL install_universityerp_demo_expansion_v1();
DROP PROCEDURE install_universityerp_demo_expansion_v1;


USE univ_erp;
SELECT (SELECT COUNT(*) FROM users_auth.users) AS users,
       (SELECT COUNT(*) FROM instructors) AS instructors,
       (SELECT COUNT(*) FROM students) AS students,
       (SELECT COUNT(*) FROM courses) AS courses,
       (SELECT COUNT(*) FROM sections) AS sections,
       (SELECT COUNT(*) FROM enrollments) AS enrollments,
       (SELECT COUNT(*) FROM grades) AS grade_rows;

SELECT s.course_id, s.room, s.capacity, COUNT(e.enrollment_id) AS occupied
FROM sections s LEFT JOIN enrollments e ON e.section_id = s.section_id
WHERE s.course_id IN ('MA201','DES240','EC230')
GROUP BY s.section_id, s.course_id, s.room, s.capacity
ORDER BY s.course_id, s.room;
