-- Tạo bảng Nhân viên
CREATE TABLE employees
(
    id         SERIAL PRIMARY KEY,
    name       VARCHAR(255)   NOT NULL,
    department VARCHAR(255)   NOT NULL,
    salary     DECIMAL(10, 2) NOT NULL
);

-- Tạo bảng Dự án
CREATE TABLE projects
(
    id     SERIAL PRIMARY KEY,
    name   VARCHAR(255)   NOT NULL,
    budget DECIMAL(10, 2) NOT NULL
);

-- Tạo bảng Phân công (Bảng trung gian N-N)
CREATE TABLE assignments
(
    employee_id INT          NOT NULL,
    project_id  INT          NOT NULL,
    role        VARCHAR(255) NOT NULL,
    PRIMARY KEY (employee_id, project_id), -- Đảm bảo không gán trùng 1 người vào 1 dự án nhiều lần
    FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE
);

-- Procedure: Thêm nhân viên
CREATE OR REPLACE PROCEDURE add_employee(p_name VARCHAR, p_department VARCHAR, p_salary DECIMAL)
    LANGUAGE plpgsql
AS
$$
BEGIN
    INSERT INTO employees(name, department, salary)
    VALUES (p_name, p_department, p_salary);
END;
$$;

-- Procedure: Thêm dự án
CREATE OR REPLACE PROCEDURE add_project(p_name VARCHAR, p_budget DECIMAL)
    LANGUAGE plpgsql
AS
$$
BEGIN
    INSERT INTO projects(name, budget)
    VALUES (p_name, p_budget);
END;
$$;

-- Procedure: Gán nhân viên vào dự án
CREATE OR REPLACE PROCEDURE assign_employee(p_employee_id INT, p_project_id INT, p_role VARCHAR)
    LANGUAGE plpgsql
AS
$$
BEGIN
    INSERT INTO assignments(employee_id, project_id, role)
    VALUES (p_employee_id, p_project_id, p_role);
END;
$$;

-- Procedure: Cập nhật lương nhân viên
CREATE OR REPLACE PROCEDURE update_employee_salary(p_employee_id INT, p_new_salary DECIMAL)
    LANGUAGE plpgsql
AS
$$
BEGIN
    UPDATE employees
    SET salary = p_new_salary
    WHERE id = p_employee_id;
END;
$$;

create or replace function list_employees_and_projects()
    returns table
            (
                employee_name varchar,
                department    varchar,
                project_name  varchar,
                role          varchar
            )
    language plpgsql
as
$$
begin
    return query select e.name as employee_name, e.department, p.name as project_name, a.role
                 from employees e
                          join assignments a on e.id = a.employee_id
                          join projects p on p.id = a.project_id
                 order by e.name asc;
end;
$$;

-- 1. Thêm 5 nhân viên mẫu
INSERT INTO employees (name, department, salary) VALUES
('Hoang Phuc', 'Backend', 22000000.00),
('Minh Anh', 'Frontend', 18000000.00),
('Tuan Kiet', 'DevOps', 28000000.00),
('Bao Ngoc', 'QA', 15000000.00),
('Viet Dung', 'Management', 35000000.00);

-- 2. Thêm 3 dự án mẫu
INSERT INTO projects (name, budget) VALUES
('Hệ thống CRM Doanh nghiệp', 50000000.00),
('Ứng dụng Mobile E-commerce', 30000000.00),
('Nền tảng Phân tích Dữ liệu', 45000000.00);

-- 3. Gán nhân viên vào dự án (Tạo dữ liệu cho bảng trung gian)
INSERT INTO assignments (employee_id, project_id, role) VALUES
(1, 1, 'Java Developer'),     -- Phuc làm CRM
(5, 1, 'Project Manager'),    -- Dung quản lý CRM
(2, 2, 'React Native Dev'),   -- Anh làm App
(4, 2, 'Manual Tester'),      -- Ngoc test App
(3, 3, 'Cloud Architect'),    -- Kiet làm Nền tảng Data
(1, 3, 'Data Engineer');      -- Phuc làm 2 dự án cùng lúc (CRM và Nền tảng Data)