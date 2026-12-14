USE eBankDB;

DROP VIEW IF EXISTS Manager_Customer_Details;
DROP VIEW IF EXISTS Manager_Employee_Details;
DROP VIEW IF EXISTS Manager_Audit_Log_View;

CREATE VIEW Manager_Customer_Details AS
SELECT 
    c.customer_id,
    c.name AS customer_name,
    c.email,
    c.phone,
    a.account_id,
    a.account_type,
    a.balance,
    a.status AS account_status,
    b.branch_name
FROM Customer c
LEFT JOIN Account a ON c.customer_id = a.customer_id
LEFT JOIN Branch b ON a.branch_id = b.branch_id;

CREATE VIEW Manager_Employee_Details AS
SELECT 
    e.employee_id,
    e.name AS employee_name,
    e.designation,
    e.hire_date,
    b.branch_name,
    b.IFSC
FROM Employee e
JOIN Branch b ON e.branch_id = b.branch_id;

CREATE VIEW Manager_Audit_Log_View AS
SELECT 
    a.log_id,
    a.employee_id,
    e.name AS employee_name,
    a.action,
    a.action_date,
    a.description
FROM Audit_Log a
LEFT JOIN Employee e ON a.employee_id = e.employee_id;