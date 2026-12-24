-- 请在空数据库 grade_system 中运行
SET NAMES utf8mb4;
CREATE TABLE sys_user (
 id INT PRIMARY KEY AUTO_INCREMENT,
 username VARCHAR(24) NOT NULL UNIQUE,
 pwd VARCHAR(80) NOT NULL,
 role ENUM('admin','teacher','student') NOT NULL
);
CREATE TABLE major (
 id INT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(40) NOT NULL UNIQUE
);
CREATE TABLE school_class (
 id INT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(40) NOT NULL UNIQUE,
 major_id INT NOT NULL,
 year_no INT NOT NULL,
 FOREIGN KEY (major_id) REFERENCES major(id)
);
CREATE TABLE student (
 id INT PRIMARY KEY AUTO_INCREMENT,
 user_id INT NOT NULL UNIQUE,
 name VARCHAR(40) NOT NULL,
 gender VARCHAR(2) NOT NULL,
 class_id INT NOT NULL,
 FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
 FOREIGN KEY (class_id) REFERENCES school_class(id)
);
CREATE TABLE teacher (
 id INT PRIMARY KEY AUTO_INCREMENT,
 user_id INT NOT NULL UNIQUE,
 name VARCHAR(40) NOT NULL,
 title VARCHAR(24) NOT NULL,
 FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
);
CREATE TABLE course (
 id INT PRIMARY KEY AUTO_INCREMENT,
 code VARCHAR(24) NOT NULL UNIQUE,
 name VARCHAR(40) NOT NULL UNIQUE,
 credit DECIMAL(4,1) NOT NULL CHECK(credit>0)
);
CREATE TABLE teaching_task (
 id INT PRIMARY KEY AUTO_INCREMENT,
 semester VARCHAR(24) NOT NULL,
 class_id INT NOT NULL,
 teacher_id INT NOT NULL,
 course_id INT NOT NULL,
 published INT NOT NULL DEFAULT 0,
 UNIQUE(semester,class_id,course_id),
 FOREIGN KEY (class_id) REFERENCES school_class(id),
 FOREIGN KEY (teacher_id) REFERENCES teacher(id),
 FOREIGN KEY (course_id) REFERENCES course(id)
);
CREATE TABLE grade (
 id INT PRIMARY KEY AUTO_INCREMENT,
 task_id INT NOT NULL,
 student_id INT NOT NULL,
 usual INT CHECK(usual BETWEEN 0 AND 100),
 exam INT CHECK(exam BETWEEN 0 AND 100),
 total DECIMAL(4,1) GENERATED ALWAYS AS (usual*0.4+exam*0.6) STORED,
 UNIQUE(task_id,student_id),
 FOREIGN KEY (task_id) REFERENCES teaching_task(id),
 FOREIGN KEY (student_id) REFERENCES student(id)
);
