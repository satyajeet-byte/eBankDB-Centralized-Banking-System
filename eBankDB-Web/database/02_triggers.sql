USE eBankDB;


-- 1. Prevent Negative Balance
DROP TRIGGER IF EXISTS prevent_negative_balance;

DELIMITER $$
CREATE TRIGGER prevent_negative_balance
BEFORE UPDATE ON Account
FOR EACH ROW
BEGIN
    IF NEW.balance < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Insufficient balance (Cannot go negative)';
    END IF;
END$$
DELIMITER ;

-- 2. Block Transactions on Frozen/Closed
DROP TRIGGER IF EXISTS block_invalid_account_txn;

DELIMITER $$
CREATE TRIGGER block_invalid_account_txn
BEFORE INSERT ON Transactions
FOR EACH ROW
BEGIN
    DECLARE acc_status VARCHAR(20);

    SELECT status INTO acc_status
    FROM Account
    WHERE account_id = NEW.account_id;

    IF acc_status = 'Frozen' OR acc_status = 'Closed' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Transactions not allowed on Frozen/Closed account';
    END IF;
END$$
DELIMITER ;


-- 3. Auto Set Transaction Date
DROP TRIGGER IF EXISTS set_txn_date;

DELIMITER $$
CREATE TRIGGER set_txn_date
BEFORE INSERT ON Transactions
FOR EACH ROW
BEGIN
    IF NEW.txn_date IS NULL THEN
        SET NEW.txn_date = NOW();
    END IF;
END$$
DELIMITER ;

-- 4. Protect account and fixed-deposit history.
DROP TRIGGER IF EXISTS delete_fd_on_close;
DROP TRIGGER IF EXISTS block_invalid_account_close;
DELIMITER $$
CREATE TRIGGER block_invalid_account_close
BEFORE UPDATE ON Account
FOR EACH ROW
BEGIN
    IF OLD.status = 'Closed' AND NEW.status <> 'Closed' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Closed accounts cannot be reopened';
    END IF;
    IF NEW.status = 'Closed' AND OLD.status <> 'Closed' THEN
        IF NEW.balance <> 0 OR EXISTS (SELECT 1 FROM Fixed_Deposit WHERE account_id=NEW.account_id AND status='Active') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Closure requires zero balance and no active fixed deposits';
        END IF;
    END IF;
END$$
DELIMITER ;

-- 5. Prevent Duplicate Beneficiary
DROP TRIGGER IF EXISTS prevent_duplicate_beneficiary;

DELIMITER $$
CREATE TRIGGER prevent_duplicate_beneficiary
BEFORE INSERT ON Beneficiary
FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1 FROM Beneficiary
        WHERE customer_id = NEW.customer_id
        AND TRIM(beneficiary_AccNum) = TRIM(NEW.beneficiary_AccNum)
    ) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Beneficiary already exists';
    END IF;
END$$
DELIMITER ;


-- 6. Audit: Account Status Change
DROP TRIGGER IF EXISTS log_account_status_change;

DELIMITER $$
CREATE TRIGGER log_account_status_change
AFTER UPDATE ON Account
FOR EACH ROW
BEGIN
    IF OLD.status <> NEW.status THEN
        IF @logged_in_employee_id IS NOT NULL THEN
            INSERT INTO Audit_Log(employee_id, action, action_date, description)
            VALUES (@logged_in_employee_id,'Account Status Changed', NOW(), CONCAT('Account ', NEW.account_id,
            ' changed from ', OLD.status,' to ', NEW.status)
            );
        END IF;
    END IF;
END$$
DELIMITER ;


-- 7. Audit: Transactions
DROP TRIGGER IF EXISTS log_transaction;

DELIMITER $$
CREATE TRIGGER log_transaction
AFTER INSERT ON Transactions
FOR EACH ROW
BEGIN
    IF @logged_in_employee_id IS NOT NULL THEN
        INSERT INTO Audit_Log(employee_id, action, action_date, description)
        VALUES (@logged_in_employee_id,'Transaction',NOW(),
            CONCAT('Txn ', NEW.txn_id,' | Acc ', NEW.account_id,' | ', NEW.txn_type,' | Amount ', NEW.amount)
        );
    END IF;
END$$
DELIMITER ;
