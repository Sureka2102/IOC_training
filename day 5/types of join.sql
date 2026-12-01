CREATE DATABASE join_demo;
USE join_demo;
CREATE TABLE departments (
    dept_id INT PRIMARY KEY,
    dept_name VARCHAR(50)
);
CREATE TABLE employees (
    emp_id INT PRIMARY KEY,
    emp_name VARCHAR(50),
    salary INT,
    dept_id INT,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);
CREATE TABLE locations (
    location_id INT PRIMARY KEY,
    dept_id INT,
    city VARCHAR(50)
);
INSERT INTO departments VALUES
(1, 'HR'),
(2, 'IT'),
(3, 'Finance'),
(4, 'Marketing');
INSERT INTO employees VALUES
(101, 'Arun', 30000, 1),
(102, 'Bala', 40000, 2),
(103, 'Charan', 35000, 2),
(104, 'Divya', 45000, 3),
(105, 'Ezhil', 25000, NULL);
INSERT INTO locations VALUES
(1, 1, 'Chennai'),
(2, 2, 'Coimbatore'),
(3, 3, 'Bangalore'),
(4, 5, 'Madurai');
SELECT e.emp_name, d.dept_name
FROM employees e
INNER JOIN departments d
ON e.dept_id = d.dept_id;

SELECT e.emp_name, d.dept_name
FROM employees e
LEFT JOIN departments d
ON e.dept_id = d.dept_id;

SELECT e.emp_name, d.dept_name
FROM employees e
RIGHT JOIN departments d
ON e.dept_id = d.dept_id;

SELECT e.emp_name, d.dept_name
FROM employees e
LEFT JOIN departments d
ON e.dept_id = d.dept_id

UNION

SELECT e.emp_name, d.dept_name
FROM employees e
RIGHT JOIN departments d
ON e.dept_id = d.dept_id;

SELECT
    e.emp_name,
    d.dept_name,
    l.city
FROM employees e
INNER JOIN departments d
ON e.dept_id = d.dept_id
INNER JOIN locations l
ON d.dept_id = l.dept_id;

