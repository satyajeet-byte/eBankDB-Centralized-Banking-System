-- Fresh setup only. Does not drop an existing database. Tables must not already exist.
/* eBankDB – Centralised Banking System Task 3: Database Schema, Index Creation & Data Insertion */
-- Database creation 
CREATE DATABASE IF NOT EXISTS eBankDB CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE eBankDB;

-- 1. TABLE CREATION WITH CONSTRAINTS

CREATE TABLE User (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('Customer', 'Employee', 'Manager') NOT NULL,
    created_at DATETIME NOT NULL
) ENGINE=InnoDB;

CREATE TABLE Branch (
    branch_id INT PRIMARY KEY AUTO_INCREMENT,
    branch_name VARCHAR(100) NOT NULL,
    address VARCHAR(200) NOT NULL,
    IFSC VARCHAR(15) UNIQUE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE Customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    address VARCHAR(200) NOT NULL,
    dob DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(user_id)
) ENGINE=InnoDB;

CREATE TABLE Employee (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    branch_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    designation VARCHAR(50) NOT NULL,
    hire_date DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(user_id),
    FOREIGN KEY (branch_id) REFERENCES Branch(branch_id)
) ENGINE=InnoDB;

CREATE TABLE Manager (
    employee_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_no VARCHAR(15) NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES Employee(employee_id)
) ENGINE=InnoDB;

CREATE TABLE Account (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    branch_id INT NOT NULL,
    balance DECIMAL(12,2) NOT NULL CHECK (balance >= 0),
    account_type ENUM('Savings', 'Current') NOT NULL,
    status ENUM('Active', 'Frozen', 'Closed') NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id),
    FOREIGN KEY (branch_id) REFERENCES Branch(branch_id),
    UNIQUE KEY uq_account_customer (account_id, customer_id)
) ENGINE=InnoDB;

CREATE TABLE Transactions (
    txn_id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    txn_type ENUM('Credit', 'Debit', 'Transfer') NOT NULL,
    amount DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    txn_date DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL,
    destination_acc INT,
    FOREIGN KEY (account_id) REFERENCES Account(account_id),
    FOREIGN KEY (destination_acc) REFERENCES Account(account_id)
) ENGINE=InnoDB;

CREATE TABLE Beneficiary (
    beneficiary_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    beneficiary_name VARCHAR(100) NOT NULL,
    beneficiary_AccNum VARCHAR(20) NOT NULL,
    date DATE NOT NULL,
    UNIQUE KEY uq_beneficiary_customer_number (customer_id, beneficiary_AccNum),
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id)
) ENGINE=InnoDB;

CREATE TABLE Fixed_Deposit (
    fd_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    account_id INT NOT NULL,
    deposit_amt DECIMAL(12,2) NOT NULL CHECK (deposit_amt > 0),
    interest_rate DECIMAL(5,2) NOT NULL CHECK (interest_rate >= 0),
    start_date DATE NOT NULL,
    maturity_date DATE NOT NULL,
    CHECK (maturity_date > start_date),
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id),
    FOREIGN KEY (account_id, customer_id) REFERENCES Account(account_id, customer_id)
) ENGINE=InnoDB;

CREATE TABLE Audit_Log (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    action VARCHAR(100) NOT NULL,
    action_date DATETIME NOT NULL,
    description VARCHAR(255),
    FOREIGN KEY (employee_id) REFERENCES Employee(employee_id)
) ENGINE=InnoDB;

-- 2. INDEX CREATION

CREATE INDEX idx_user_role ON User(role);
CREATE INDEX idx_account_customer ON Account(customer_id);
CREATE INDEX idx_transactions_account ON Transactions(account_id);
CREATE INDEX idx_fd_customer ON Fixed_Deposit(customer_id);
CREATE INDEX idx_audit_employee ON Audit_Log(employee_id);

