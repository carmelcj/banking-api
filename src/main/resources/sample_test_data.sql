-- ============================================================
-- Banking Mini Core System — Sample Test Data
-- Run AFTER schema.sql and after the app has started once
-- (Hibernate creates tables; this script populates them)
-- ============================================================

USE banking_db;

-- ============================================================
-- Customers
-- ============================================================
INSERT INTO customers (first_name, last_name, email, phone, address, pan_number, active)
VALUES
  ('Ravi',    'Kumar',   'ravi.kumar@example.com',   '9876543210', '12 Anna Salai, Chennai',       'ABCDE1234F', TRUE),
  ('Priya',   'Sharma',  'priya.sharma@example.com', '9845012345', '45 MG Road, Bengaluru',         'FGHIJ5678K', TRUE),
  ('Arjun',   'Mehta',   'arjun.mehta@example.com',  '9900112233', '78 FC Road, Pune',              'LMNOP9012Q', TRUE),
  ('Sneha',   'Nair',    'sneha.nair@example.com',   '9988776655', '3 Marine Drive, Mumbai',        'RSTUV3456W', TRUE),
  ('Vikram',  'Das',     'vikram.das@example.com',   '9123456789', '22 Park Street, Kolkata',       'XYZAB7890C', FALSE); -- inactive customer

-- ============================================================
-- Accounts  (account_number generated from ID, e.g. SAV + 10-digit zero-padded ID)
-- ============================================================
INSERT INTO accounts (account_number, account_type, balance, active, customer_id)
VALUES
  ('SAV0000000001', 'SAVINGS',  15000.00, TRUE,  1),  -- Ravi's savings
  ('CUR0000000002', 'CURRENT',  50000.00, TRUE,  2),  -- Priya's current
  ('SAV0000000003', 'SAVINGS',   8500.00, TRUE,  3),  -- Arjun's savings
  ('SAV0000000004', 'SAVINGS',    500.00, TRUE,  4),  -- Sneha's savings (at min balance)
  ('CUR0000000005', 'CURRENT',      0.00, FALSE, 5);  -- Vikram's inactive account

-- ============================================================
-- Transactions
-- ============================================================
INSERT INTO transactions (transaction_ref, transaction_type, status, amount, balance_before, balance_after, related_account_number, description, account_id)
VALUES
  -- Ravi: initial deposit
  ('DEP001',          'DEPOSIT',         'SUCCESS', 20000.00,     0.00, 20000.00, NULL,             'Initial deposit',        1),
  -- Ravi: withdrawal
  ('WDR001',          'WITHDRAWAL',      'SUCCESS',  5000.00, 20000.00, 15000.00, NULL,             'ATM withdrawal',         1),
  -- Priya: initial deposit
  ('DEP002',          'DEPOSIT',         'SUCCESS', 50000.00,     0.00, 50000.00, NULL,             'Business credit',        2),
  -- Arjun: initial deposit
  ('DEP003',          'DEPOSIT',         'SUCCESS', 10000.00,     0.00, 10000.00, NULL,             'Salary credit',          3),
  -- Arjun: withdrawal
  ('WDR002',          'WITHDRAWAL',      'SUCCESS',  1500.00, 10000.00,  8500.00, NULL,             'Bill payment',           3),
  -- Transfer: Ravi → Priya (debit + credit pair)
  ('TRF-ABCD1234-D',  'TRANSFER_DEBIT',  'SUCCESS',  2000.00, 17000.00, 15000.00, 'CUR0000000002', 'Rent payment',           1),
  ('TRF-ABCD1234-C',  'TRANSFER_CREDIT', 'SUCCESS',  2000.00, 48000.00, 50000.00, 'SAV0000000001', 'Rent payment',           2),
  -- Sneha: deposit to reach min balance
  ('DEP004',          'DEPOSIT',         'SUCCESS',   500.00,     0.00,   500.00, NULL,             'Minimum balance load',   4);

-- ============================================================
-- Audit Logs (sample entries)
-- ============================================================
INSERT INTO audit_logs (entity_type, entity_id, action, performed_by, details)
VALUES
  ('TRANSACTION', 'N/A', 'DEPOSIT',   'SYSTEM', 'Method: deposit | Account: SAV0000000001 | Amount: 20000.00'),
  ('TRANSACTION', 'N/A', 'WITHDRAWAL','SYSTEM', 'Method: withdraw | Account: SAV0000000001 | Amount: 5000.00'),
  ('TRANSACTION', 'N/A', 'DEPOSIT',   'SYSTEM', 'Method: deposit | Account: CUR0000000002 | Amount: 50000.00'),
  ('TRANSACTION', 'N/A', 'TRANSFER',  'SYSTEM', 'Method: transfer | From: SAV0000000001 | To: CUR0000000002 | Amount: 2000.00');
