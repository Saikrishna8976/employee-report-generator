CREATE TABLE IF NOT EXISTS employees (
    employee_id INTEGER PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    department VARCHAR(100) NOT NULL,
    salary DECIMAL(12, 2) NOT NULL,

    CONSTRAINT chk_employee_id
        CHECK (employee_id > 0),

    CONSTRAINT chk_employee_name
        CHECK (TRIM(name) <> ''),

    CONSTRAINT chk_employee_department
        CHECK (TRIM(department) <> ''),

    CONSTRAINT chk_employee_salary
        CHECK (salary >= 0)
);

CREATE INDEX IF NOT EXISTS idx_employee_department
    ON employees(department);