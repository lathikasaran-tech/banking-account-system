-- ============================================================================
-- Banking Account Management System - Optional Sample Seed SQL
-- Note: The Spring Boot DataInitializer also seeds these exact demo users
-- automatically on first startup when the users table is empty.
-- Password for all demo users below: Demo@1234
-- ============================================================================

USE banking_system;

INSERT INTO users (customer_id, full_name, email, phone, address, password, role, created_at)
VALUES
('CUST-1001', 'Aarav Sharma', 'aarav@bankdemo.com', '+91 98765 43210', '42 MG Road, Bengaluru, Karnataka 560001',
 '$2a$10$IIfHGGTppF9Yy5sWdyfPsOGu2I/Qo78jDC4DmVll8iijJkwkBmJRy', 'ROLE_USER', NOW()),
('CUST-1002', 'Priya Nair', 'priya@bankdemo.com', '+91 91234 56789', '18 Marine Drive, Kochi, Kerala 682031',
 '$2a$10$IIfHGGTppF9Yy5sWdyfPsOGu2I/Qo78jDC4DmVll8iijJkwkBmJRy', 'ROLE_USER', NOW());

INSERT INTO bank_accounts (account_number, account_name, account_type, balance, branch_name, status, user_id, created_at)
VALUES
('1001002001', 'Primary Savings', 'SAVINGS', 12450.00, 'Bengaluru Central Branch', 'ACTIVE',
 (SELECT id FROM users WHERE email = 'aarav@bankdemo.com'), NOW()),
('1001002002', 'Everyday Checking', 'CHECKING', 3820.50, 'Indiranagar Branch', 'ACTIVE',
 (SELECT id FROM users WHERE email = 'aarav@bankdemo.com'), NOW()),
('1002003001', 'Horizon Savings', 'SAVINGS', 8950.00, 'Kochi Harbour Branch', 'ACTIVE',
 (SELECT id FROM users WHERE email = 'priya@bankdemo.com'), NOW());

INSERT INTO transactions (reference_number, transaction_type, amount, balance_after, description, counterparty_acct, counterparty_name, status, bank_account_id, created_at)
VALUES
('TXN-SEED0001', 'DEPOSIT', 10000.00, 10000.00, 'Opening Account Deposit', NULL, NULL, 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1001002001'), DATE_SUB(NOW(), INTERVAL 12 DAY)),
('TXN-SEED0002', 'DEPOSIT', 3200.00, 13200.00, 'Monthly Salary Credit', NULL, NULL, 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1001002001'), DATE_SUB(NOW(), INTERVAL 7 DAY)),
('TXN-SEED0003', 'WITHDRAWAL', 250.00, 12950.00, 'ATM Cash Withdrawal', NULL, NULL, 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1001002001'), DATE_SUB(NOW(), INTERVAL 5 DAY)),
('TXN-SEED0004', 'TRANSFER_OUT', 500.00, 12450.00, 'Monthly Rent Share (To Priya Nair)', '1002003001', 'Priya Nair', 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1001002001'), DATE_SUB(NOW(), INTERVAL 2 DAY)),
('TXN-SEED0005', 'DEPOSIT', 4200.00, 4200.00, 'Checking Initial Funding', NULL, NULL, 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1001002002'), DATE_SUB(NOW(), INTERVAL 6 DAY)),
('TXN-SEED0006', 'WITHDRAWAL', 379.50, 3820.50, 'Utility & Broadband Bill', NULL, NULL, 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1001002002'), DATE_SUB(NOW(), INTERVAL 1 DAY)),
('TXN-SEED0007', 'DEPOSIT', 8450.00, 8450.00, 'Opening Account Deposit', NULL, NULL, 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1002003001'), DATE_SUB(NOW(), INTERVAL 10 DAY)),
('TXN-SEED0008', 'TRANSFER_IN', 500.00, 8950.00, 'Monthly Rent Share (From Aarav Sharma)', '1001002001', 'Aarav Sharma', 'COMPLETED',
 (SELECT id FROM bank_accounts WHERE account_number = '1002003001'), DATE_SUB(NOW(), INTERVAL 2 DAY));
