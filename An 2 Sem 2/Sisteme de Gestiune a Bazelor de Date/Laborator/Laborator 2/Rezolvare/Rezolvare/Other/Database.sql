CREATE DATABASE Management
Use Management

CREATE TABLE employees (
id INT PRIMARY KEY IDENTITY(1,1),
name NVARCHAR(100) NOT NULL,
department_id INT NOT NULL,
salary DECIMAL(10, 2) NOT NULL
)

INSERT INTO employees (name, department_id, salary) VALUES
('Petru Popescu', 1, 5000.00),
('Maria Popescu', 2, 6000.00),
('Paul Popescu', 3, 4500.00)

SELECT * FROM employees

UPDATE employees SET salary = 9000.00 WHERE id = 1

DELETE FROM employees WHERE name='New Guy'

UPDATE employees SET salary = 6000.00 WHERE id = 2
UPDATE employees SET salary = 4500.00 WHERE id = 3