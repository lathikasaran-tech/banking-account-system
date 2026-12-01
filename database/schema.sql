-- ============================================================================
-- Banking Account Management System - MySQL Database Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS banking_system
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE banking_system;

-- Drop tables in dependency order if re-initializing
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS bank_accounts;
DROP TABLE IF EXISTS users;

-- ----------------------------------------------------------------------------
-- Table: users (Customers)
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id     VARCHAR(20)  NOT NULL UNIQUE,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(120) NOT NULL UNIQUE,
    phone           VARCHAR(20)  NOT NULL,
    address         VARCHAR(255) NOT NULL,
    password        VARCHAR(255) NOT NULL,
    role            VARCHAR(30)  NOT NULL DEFAULT 'ROLE_USER',
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_users_email (email),
    INDEX idx_users_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: bank_accounts
-- ----------------------------------------------------------------------------
CREATE TABLE bank_accounts (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number  VARCHAR(20)    NOT NULL UNIQUE,
    account_name    VARCHAR(80)    NOT NULL,
    account_type    VARCHAR(20)    NOT NULL,
    balance         DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    branch_name     VARCHAR(80)    NOT NULL DEFAULT 'Main Branch',
    status          VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    user_id         BIGINT         NOT NULL,
    created_at      DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_bank_accounts_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE,
    CONSTRAINT chk_balance_non_negative CHECK (balance >= 0.00),
    INDEX idx_accounts_number (account_number),
    INDEX idx_accounts_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: transactions
-- ----------------------------------------------------------------------------
CREATE TABLE transactions (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference_number    VARCHAR(32)    NOT NULL UNIQUE,
    transaction_type    VARCHAR(20)    NOT NULL,
    amount              DECIMAL(15, 2) NOT NULL,
    balance_after       DECIMAL(15, 2) NOT NULL,
    description         VARCHAR(255),
    counterparty_acct   VARCHAR(20),
    counterparty_name   VARCHAR(100),
    status              VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED',
    bank_account_id     BIGINT         NOT NULL,
    created_at          DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (bank_account_id) REFERENCES bank_accounts (id)
        ON DELETE CASCADE,
    CONSTRAINT chk_amount_positive CHECK (amount > 0.00),
    INDEX idx_tx_account_date (bank_account_id, created_at DESC),
    INDEX idx_tx_type (transaction_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
