-- Works in phpMyAdmin (XAMPP / MariaDB 10.4+ or MySQL 8): create the database, open the SQL or Import tab, run this file.
-- Foreign keys need InnoDB and the same collation on every table, so both are set explicitly below.

CREATE DATABASE IF NOT EXISTS hm_teams CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hm_teams;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS notification, grade, submission_file, submission, assignment_recipient,
    assignment_file, assignment, course_material_file, course_material, enrollment, course,
    teacher, student, users, program, department;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. department -------------------------------------------------------------
CREATE TABLE department (
    department_id   INT          NOT NULL AUTO_INCREMENT,
    department_name VARCHAR(50)  NOT NULL,
    PRIMARY KEY (department_id),
    UNIQUE KEY uq_department_name (department_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. program (each program belongs to one department) -----------------------
CREATE TABLE program (
    program_id    INT         NOT NULL AUTO_INCREMENT,
    program_name  VARCHAR(50) NOT NULL,
    department_id INT         NOT NULL,
    PRIMARY KEY (program_id),
    UNIQUE KEY uq_program_name (program_name),
    KEY idx_program_department (department_id),
    CONSTRAINT fk_program_department FOREIGN KEY (department_id)
        REFERENCES department (department_id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. users (one row for every administrator, teacher and student) -----------
CREATE TABLE users (
    user_id       VARCHAR(20) NOT NULL,
    full_name     VARCHAR(50) NOT NULL,
    email         VARCHAR(50) NOT NULL,
    password_salt CHAR(32)    NOT NULL,
    password_hash CHAR(64)    NOT NULL,
    role          ENUM('ADMINISTRATOR','TEACHER','STUDENT') NOT NULL,
    is_active     TINYINT(1)  NOT NULL DEFAULT 1,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_email (email),
    CONSTRAINT chk_users_salt CHECK (password_salt REGEXP '^[0-9a-f]{32}$'),
    CONSTRAINT chk_users_hash CHECK (password_hash REGEXP '^[0-9a-f]{64}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. student ----------------------------------------------------------------
CREATE TABLE student (
    student_id VARCHAR(20) NOT NULL,
    dob        DATE        NOT NULL,
    contact    VARCHAR(15) NOT NULL,
    semester   TINYINT     NOT NULL,
    program_id INT         NOT NULL,
    PRIMARY KEY (student_id),
    KEY idx_student_program (program_id),
    CONSTRAINT fk_student_user    FOREIGN KEY (student_id) REFERENCES users (user_id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_student_program FOREIGN KEY (program_id) REFERENCES program (program_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_student_id       CHECK (student_id REGEXP '^[0-9]{11}$'),
    CONSTRAINT chk_student_contact  CHECK (contact REGEXP '^[0-9]+$'),
    CONSTRAINT chk_student_semester CHECK (semester BETWEEN 1 AND 8)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. teacher ----------------------------------------------------------------
CREATE TABLE teacher (
    teacher_id    VARCHAR(20) NOT NULL,
    contact       VARCHAR(15) NOT NULL,
    teacher_rank  ENUM('Permanent Faculty','Visiting Professor') NOT NULL,
    department_id INT         NOT NULL,
    PRIMARY KEY (teacher_id),
    KEY idx_teacher_department (department_id),
    CONSTRAINT fk_teacher_user       FOREIGN KEY (teacher_id) REFERENCES users (user_id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_teacher_department FOREIGN KEY (department_id) REFERENCES department (department_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_teacher_id      CHECK (teacher_id REGEXP '^[0-9]{1,6}$'),
    CONSTRAINT chk_teacher_contact CHECK (contact REGEXP '^[0-9]+$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. course (teacher is optional until the admin assigns one) ---------------
CREATE TABLE course (
    course_id          VARCHAR(10)  NOT NULL,
    course_name        VARCHAR(50)  NOT NULL,
    course_description VARCHAR(300)     NULL DEFAULT NULL,
    teacher_id         VARCHAR(20)      NULL DEFAULT NULL,
    is_active          TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (course_id),
    KEY idx_course_teacher (teacher_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (teacher_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. enrollment (student <-> course, many-to-many) --------------------------
CREATE TABLE enrollment (
    student_id VARCHAR(20) NOT NULL,
    course_id  VARCHAR(10) NOT NULL,
    PRIMARY KEY (student_id, course_id),
    KEY idx_enrollment_course (course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_enrollment_course  FOREIGN KEY (course_id)  REFERENCES course (course_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. course_material --------------------------------------------------------
CREATE TABLE course_material (
    material_id   INT          NOT NULL AUTO_INCREMENT,
    course_id     VARCHAR(10)  NOT NULL,
    title         VARCHAR(50)  NOT NULL,
    description   VARCHAR(300)     NULL DEFAULT NULL,
    material_link VARCHAR(255)     NULL DEFAULT NULL,
    uploaded_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (material_id),
    KEY idx_material_course (course_id),
    CONSTRAINT fk_material_course FOREIGN KEY (course_id) REFERENCES course (course_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. course_material_file (a material can have several files) ---------------
CREATE TABLE course_material_file (
    file_id     INT          NOT NULL AUTO_INCREMENT,
    material_id INT          NOT NULL,
    file_name   VARCHAR(255) NOT NULL,
    file_data   MEDIUMBLOB   NOT NULL,
    PRIMARY KEY (file_id),
    KEY idx_material_file_material (material_id),
    CONSTRAINT fk_material_file_material FOREIGN KEY (material_id) REFERENCES course_material (material_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. assignment ------------------------------------------------------------
CREATE TABLE assignment (
    assignment_id  INT          NOT NULL AUTO_INCREMENT,
    course_id      VARCHAR(10)  NOT NULL,
    title          VARCHAR(50)  NOT NULL,
    instructions   VARCHAR(500) NOT NULL,
    deadline       DATETIME     NOT NULL,
    total_marks    SMALLINT     NOT NULL,
    reference_link VARCHAR(255)     NULL DEFAULT NULL,
    PRIMARY KEY (assignment_id),
    KEY idx_assignment_course (course_id),
    CONSTRAINT fk_assignment_course FOREIGN KEY (course_id) REFERENCES course (course_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_assignment_marks CHECK (total_marks BETWEEN 1 AND 999)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. assignment_file (optional reference files) ----------------------------
CREATE TABLE assignment_file (
    file_id       INT          NOT NULL AUTO_INCREMENT,
    assignment_id INT          NOT NULL,
    file_name     VARCHAR(255) NOT NULL,
    file_data     MEDIUMBLOB   NOT NULL,
    PRIMARY KEY (file_id),
    KEY idx_assignment_file_assignment (assignment_id),
    CONSTRAINT fk_assignment_file_assignment FOREIGN KEY (assignment_id) REFERENCES assignment (assignment_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. assignment_recipient (assignment <-> student, many-to-many) -----------
CREATE TABLE assignment_recipient (
    assignment_id INT         NOT NULL,
    student_id    VARCHAR(20) NOT NULL,
    PRIMARY KEY (assignment_id, student_id),
    KEY idx_recipient_student (student_id),
    CONSTRAINT fk_recipient_assignment FOREIGN KEY (assignment_id) REFERENCES assignment (assignment_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_recipient_student    FOREIGN KEY (student_id)    REFERENCES student (student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. submission (one row per version; only a recipient can submit) ---------
CREATE TABLE submission (
    submission_id      INT          NOT NULL AUTO_INCREMENT,
    assignment_id      INT          NOT NULL,
    student_id         VARCHAR(20)  NOT NULL,
    submission_version SMALLINT     NOT NULL,
    submitted_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submission_link    VARCHAR(255)     NULL DEFAULT NULL,
    PRIMARY KEY (submission_id),
    UNIQUE KEY uq_submission_version (assignment_id, student_id, submission_version),
    CONSTRAINT fk_submission_recipient FOREIGN KEY (assignment_id, student_id)
        REFERENCES assignment_recipient (assignment_id, student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_submission_version CHECK (submission_version >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. submission_file (files of one submitted version) ----------------------
CREATE TABLE submission_file (
    file_id       INT          NOT NULL AUTO_INCREMENT,
    submission_id INT          NOT NULL,
    file_name     VARCHAR(255) NOT NULL,
    file_data     MEDIUMBLOB   NOT NULL,
    PRIMARY KEY (file_id),
    KEY idx_submission_file_submission (submission_id),
    CONSTRAINT fk_submission_file_submission FOREIGN KEY (submission_id) REFERENCES submission (submission_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. grade (at most one per submitted version) -----------------------------
CREATE TABLE grade (
    submission_id  INT          NOT NULL,
    obtained_marks SMALLINT     NOT NULL,
    feedback       VARCHAR(200)     NULL DEFAULT NULL,
    graded_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (submission_id),
    CONSTRAINT fk_grade_submission FOREIGN KEY (submission_id) REFERENCES submission (submission_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_grade_marks CHECK (obtained_marks >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 16. notification (shown on the Notifications tab) -------------------------
CREATE TABLE notification (
    notification_id INT          NOT NULL AUTO_INCREMENT,
    user_id         VARCHAR(20)  NOT NULL,
    message         VARCHAR(255) NOT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notification_id),
    KEY idx_notification_user (user_id),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Starting data (the same lists the Java dropdowns use, plus the three demo accounts)
-- Demo logins: 1001 / admin123, 2001 / teacher123, 04072413001 / student123
-- ---------------------------------------------------------------------------
INSERT INTO department (department_name) VALUES
    ('Computer Science'), ('Software Engineering'), ('Business Administration'), ('Information Technology');

INSERT INTO program (program_name, department_id) VALUES
    ('BS Computer Science',      (SELECT department_id FROM department WHERE department_name = 'Computer Science')),
    ('BS Software Engineering',  (SELECT department_id FROM department WHERE department_name = 'Software Engineering')),
    ('BBA',                      (SELECT department_id FROM department WHERE department_name = 'Business Administration')),
    ('BS Information Technology',(SELECT department_id FROM department WHERE department_name = 'Information Technology'));

INSERT INTO users (user_id, full_name, email, password_salt, password_hash, role, is_active) VALUES
 ('1001', 'System Administrator', 'admin@hmteams.edu',
  'a1b2c3d4e5f60718293a4b5c6d7e8f90', '0212b518b03b50cc62a0dadc9e897f48190e21e0af3ba93665b4b0085885e265', 'ADMINISTRATOR', 1),
 ('2001', 'Dr. Ayesha Khan', 'ayesha@qau.edu',
  '0f1e2d3c4b5a69788796a5b4c3d2e1f0', '9e72d7eeaf4d8943121904a844199f738eef81bb3ddeeed64e9af7535441fcc7', 'TEACHER', 1),
 ('04072413001', 'Ali', 'ali@student.qau.edu',
  '9a8b7c6d5e4f30211203f4e5d6c7b8a9', '0a59290bd9473e2b43073ad3864c2070e1dac2c3955bac07e81dd22cb7d2afa8', 'STUDENT', 1);

INSERT INTO teacher (teacher_id, contact, teacher_rank, department_id) VALUES
    ('2001', '03001234567', 'Permanent Faculty', (SELECT department_id FROM department WHERE department_name = 'Computer Science'));

INSERT INTO student (student_id, dob, contact, semester, program_id) VALUES
    ('04072413001', '2004-03-15', '03001112222', 5, (SELECT program_id FROM program WHERE program_name = 'BS Computer Science'));

INSERT INTO course (course_id, course_name, course_description, teacher_id, is_active) VALUES
    ('CS-322', 'Software Construction', 'Design and construction of software.', '2001', 1);

INSERT INTO enrollment (student_id, course_id) VALUES ('04072413001', 'CS-322');

INSERT INTO assignment (assignment_id, course_id, title, instructions, deadline, total_marks) VALUES
    (310245, 'CS-322', 'Use Case Diagram', 'Prepare the system use case diagram.', DATE_ADD(NOW(), INTERVAL 7 DAY), 20);

INSERT INTO assignment_recipient (assignment_id, student_id) VALUES (310245, '04072413001');

INSERT INTO course_material (material_id, course_id, title, description, material_link) VALUES
    (700123, 'CS-322', 'Lecture 3 Slides', 'Introduction to software design.', 'https://example.com/lecture3');

INSERT INTO notification (user_id, message) VALUES
    ('04072413001', 'New assignment ''Use Case Diagram'' is due in 7 days.');

-- Make the next generated IDs continue from the numbers used on the Java screens.
ALTER TABLE assignment      AUTO_INCREMENT = 310246;
ALTER TABLE course_material AUTO_INCREMENT = 700124;
ALTER TABLE submission      AUTO_INCREMENT = 873923;
