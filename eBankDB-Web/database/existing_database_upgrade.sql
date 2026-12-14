-- Back up and stop Tomcat before running. Does not delete existing rows.
USE eBankDB;
ALTER TABLE `User` MODIFY password VARCHAR(255) NOT NULL;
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


-- Run demo_password_migration.sql separately ONLY for the original demonstration users.
-- Existing FD dates and invalid beneficiaries need manual review; no silent edits are made.
