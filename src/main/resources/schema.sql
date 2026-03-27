-- ============================================================
-- Banking Mini Core System — Database Schema
-- MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

-- ============================================================
-- Table: customers
-- ============================================================
CREATE TABLE IF NOT EXISTS customers (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    first_name  VARCHAR(255)    NOT NULL,
    last_name   VARCHAR(255)    NOT NULL,
    email       VARCHAR(255)    NOT NULL,
    phone       VARCHAR(20)     NOT NULL,
    address     TEXT,
    pan_number  VARCHAR(10)     NOT NULL,
    active      BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_customer_email     (email),
    UNIQUE KEY uq_customer_pan       (pan_number)
);

-- ============================================================
-- Table: accounts
-- ============================================================
CREATE TABLE IF NOT EXISTS accounts (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    account_number  VARCHAR(20)     NULL,         -- nullable during two-step creation
    account_type    VARCHAR(20)     NOT NULL,     -- SAVINGS | CURRENT
    balance         DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    customer_id     BIGINT          NOT NULL,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_account_number (account_number),
    CONSTRAINT fk_account_customer
        FOREIGN KEY (customer_id) REFERENCES customers (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- Table: transactions
-- ============================================================
CREATE TABLE IF NOT EXISTS transactions (
    id                      BIGINT          NOT NULL AUTO_INCREMENT,
    transaction_ref         VARCHAR(50)     NOT NULL,
    transaction_type        VARCHAR(30)     NOT NULL,   -- DEPOSIT | WITHDRAWAL | TRANSFER_DEBIT | TRANSFER_CREDIT
    status                  VARCHAR(20)     NOT NULL DEFAULT 'PENDING',   -- PENDING | SUCCESS | FAILED
    amount                  DECIMAL(15, 2)  NOT NULL,
    balance_before          DECIMAL(15, 2),
    balance_after           DECIMAL(15, 2),
    related_account_number  VARCHAR(20),
    description             VARCHAR(255),
    account_id              BIGINT          NOT NULL,
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_transaction_ref (transaction_ref),
    CONSTRAINT fk_transaction_account
        FOREIGN KEY (account_id) REFERENCES accounts (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_txn_account_created (account_id, created_at DESC)
);

-- ============================================================
-- Table: audit_logs
-- ============================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    entity_type   VARCHAR(50),
    entity_id     VARCHAR(100),
    action        VARCHAR(100) NOT NULL,
    performed_by  VARCHAR(100),
    details       TEXT,
    ip_address    VARCHAR(50),
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_audit_entity   (entity_type, entity_id),
    INDEX idx_audit_action   (action),
    INDEX idx_audit_created  (created_at DESC)
);
