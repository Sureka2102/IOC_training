USE join_demo;
CREATE TABLE students (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(50),
    dept_id INT
);
SHOW TABLES;
CREATE TABLE departments_3nf (
    dept_id INT PRIMARY KEY,
    dept_name VARCHAR(50)
);
INSERT INTO departments_3nf VALUES
(10, 'CSE'),
(20, 'AIDS');

INSERT INTO students VALUES
(1, 'Arun', 10),
(2, 'Bala', 20),
(3, 'Charan', 10);

SELECT s.student_id, s.student_name,
       d.dept_name
FROM students s
JOIN departments_3nf d
ON s.dept_id = d.dept_id;

#Boyce-Codd Normal Form (BCNF)
CREATE TABLE student_instructor (
    student VARCHAR(50),
    instructor VARCHAR(50),
    PRIMARY KEY (student, instructor)
);
CREATE TABLE instructor_subject (
    instructor VARCHAR(50) PRIMARY KEY,
    subject VARCHAR(50)
);
INSERT INTO student_instructor VALUES
('Arun', 'Kumar'),
('Bala', 'Ravi'),
('Charan', 'Kumar'),
('Arun', 'Ravi');

INSERT INTO instructor_subject VALUES
('Kumar', 'Java'),
('Ravi', 'Python');

SELECT si.student,
       si.instructor,
       isub.subject
FROM student_instructor si
JOIN instructor_subject isub
ON si.instructor = isub.instructor;
