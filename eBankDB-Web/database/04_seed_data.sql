-- Fresh empty schema only. Demo accounts, not real customer data.
USE eBankDB;
START TRANSACTION;
INSERT INTO User (username, password, role, created_at) VALUES
('cust1', 'pbkdf2$600000$fNL8b/gd1GCyog/tr2xc2A==$z8SAMDrrkEBBRSALpwRJV5gERoBx+VCAYAYESNYhKhk=', 'Customer', NOW()),
('cust2', 'pbkdf2$600000$sqUKHxi68GZCuv+lSDnNmg==$R2tM21lN+ACr3ZVoc1XTkpClkqYf7j8afn11D3uJFPA=', 'Customer', NOW()),
('cust3', 'pbkdf2$600000$p87Ryx0DC5cGBe84MCFnkQ==$4r8OGTF39ajmmoD2uqxp+7pl2bpckE7SVU8oLkJj5D4=', 'Customer', NOW()),
('emp1', 'pbkdf2$600000$2EynRcDpyEbEGI7up6ZIPg==$+4Dl5zHjAXLFwHRmnkPXi+W4k4CpPeyyJD2RB+DIhKA=', 'Employee', NOW()),
('mgr1', 'pbkdf2$600000$o1kfhU6mOifBfxBZa3jbxg==$DLf79Tn8j1ISyeVrhIbd/8WSswIzQdjZrLI9vt/v4bU=', 'Manager', NOW()),
('mgr2', 'pbkdf2$600000$3Kti2y+o9VbvecVV2NeVWg==$cHNW+sxbn8NDquH+rvHFaygbljKc11vxIjJpfh+YMNk=', 'Manager', NOW());

INSERT INTO Branch (branch_name, address, IFSC) VALUES
('Connaught Place', 'New Delhi', 'EBNK0001'),
('Karol Bagh', 'New Delhi', 'EBNK0002');

INSERT INTO Customer (user_id, name, email, phone, address, dob) VALUES
(1, 'Rahul Mehta', 'rahul@example.test', '0000000001', 'Delhi', '1998-05-12'),
(2, 'Aman Gupta', 'aman@example.test', '0000000002', 'Noida', '1999-03-15'),
(3, 'Neha Singh', 'neha@example.test', '0000000003', 'Gurgaon', '1997-07-22');

INSERT INTO Employee (user_id, branch_id, name, designation, hire_date) VALUES
(4, 1, 'Ravi Kumar', 'Clerk', '2021-04-10'),
(5, 1, 'Ankit Sharma', 'Branch Manager', '2019-09-18'),
(6, 2, 'Pooja Mehta', 'Branch Manager', '2018-06-25');

INSERT INTO Manager (employee_id, name, email, phone_no) VALUES
(2, 'Ankit Sharma', 'ankit@example.test', '0000000004'),
(3, 'Pooja Mehta', 'pooja@example.test', '0000000005');

INSERT INTO Account (customer_id, branch_id, balance, account_type, status, created_at) VALUES
(1,1,50000,'Savings','Active',NOW()), (2,1,30000,'Savings','Active',NOW()), (3,2,75000,'Current','Active',NOW());
-- Opening credits less fixed deposits and successful transfer match the displayed balances.
INSERT INTO Transactions(account_id, txn_type, amount, txn_date, status, destination_acc) VALUES
(1,'Credit',75000,NOW(),'Deposit',NULL), (2,'Credit',50000,NOW(),'Deposit',NULL), (3,'Credit',115000,NOW(),'Deposit',NULL),
(1,'Debit',20000,NOW(),'FD Created',NULL), (2,'Debit',25000,NOW(),'FD Created',NULL), (3,'Debit',40000,NOW(),'FD Created',NULL),
(1,'Transfer',5000,NOW(),'Success',2), (2,'Credit',5000,NOW(),'Success',1), (3,'Transfer',10000,NOW(),'Pending',1);
INSERT INTO Beneficiary(customer_id, beneficiary_name, beneficiary_AccNum, date) VALUES
(1,'Aman Gupta','2',CURDATE()), (2,'Neha Singh','3',CURDATE()), (3,'Rahul Mehta','1',CURDATE());
INSERT INTO Fixed_Deposit(customer_id,account_id,deposit_amt,interest_rate,start_date,maturity_date,status) VALUES
(1,1,20000,6.5,CURDATE(),DATE_ADD(CURDATE(),INTERVAL 1 YEAR),'Active'),
(2,2,25000,6.8,CURDATE(),DATE_ADD(CURDATE(),INTERVAL 18 MONTH),'Active'),
(3,3,40000,7.1,CURDATE(),DATE_ADD(CURDATE(),INTERVAL 2 YEAR),'Active');
INSERT INTO Audit_Log(employee_id,action,action_date,description) VALUES
(1,'Account Opened',NOW(),'Demo savings account opened'), (2,'FD Created',NOW(),'Demo fixed deposit created'), (3,'Account Reviewed',NOW(),'Demo account reviewed');
COMMIT;
