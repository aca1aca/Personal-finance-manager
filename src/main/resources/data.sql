-- Demo data, loaded on every start (the H2 database is in memory).
-- Dates use the YYYY-MM-DD format.

-- Administrator, password: admin
INSERT INTO users (first_name, last_name, email, password, date_of_birth, role, image_url, registration_date, blocked, last_active, created_at, updated_at, created_by, updated_by)
VALUES ('Marko', 'Markovic', 'marko123@gmail.com', '$2a$12$my1BOCm.ky60c.AqXO2dpuAzcnEFaXOtciWSig1c7QTmU83JY0a1y', '2000-05-03', 'ADMIN', '', '2025-08-16', FALSE, NOW(), '2025-08-16 10:00:00', '2025-08-16 10:00:00', 'system', 'system');

-- Test user
INSERT INTO users (first_name, last_name, email, password, date_of_birth, role, image_url, registration_date, blocked, last_active, created_at, updated_at, created_by, updated_by)
VALUES ('David', 'Kolic', 'davidkolic@example.com', '$2a$12$qH89b014CdbpiPUWyuaVF.w6bkxcrXK5373xN2LJHh7Q86845iDGO', '2004-11-13', 'USER', '', '2025-08-16', FALSE, NOW(), '2025-08-16 10:00:00', '2025-08-16 10:00:00', 'system', 'system');

-- Currencies: value of one unit in EUR
INSERT INTO currencies (code, rate_to_eur, created_at, updated_at, created_by, updated_by) VALUES ('RSD', 0.085, NOW(), NOW(), 'system', 'system');
INSERT INTO currencies (code, rate_to_eur, created_at, updated_at, created_by, updated_by) VALUES ('USD', 0.86, NOW(), NOW(), 'system', 'system');
INSERT INTO currencies (code, rate_to_eur, created_at, updated_at, created_by, updated_by) VALUES ('EUR', 1.00, NOW(), NOW(), 'system', 'system');

-- David's wallets (balances match the transactions below)
INSERT INTO wallets (name, initial_balance, current_balance, created_date, currency_id, user_id, savings, archived, created_at, updated_at, created_by, updated_by)
VALUES ('Dinar account', 10000, 197249.50, '2025-08-17', 1, 2, FALSE, FALSE, NOW(), NOW(), 'system', 'system');
INSERT INTO wallets (name, initial_balance, current_balance, created_date, currency_id, user_id, savings, archived, created_at, updated_at, created_by, updated_by)
VALUES ('Savings', 1000, 1850, '2025-08-17', 3, 2, TRUE, FALSE, NOW(), NOW(), 'system', 'system');

-- Predefined (global) categories: owner_id is NULL
INSERT INTO categories (name, type, predefined, owner_id, created_at, updated_at, created_by, updated_by) VALUES ('Groceries', 'EXPENSE', TRUE, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO categories (name, type, predefined, owner_id, created_at, updated_at, created_by, updated_by) VALUES ('Utilities', 'EXPENSE', TRUE, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO categories (name, type, predefined, owner_id, created_at, updated_at, created_by, updated_by) VALUES ('Miscellaneous', 'EXPENSE', TRUE, NULL, NOW(), NOW(), 'system', 'system');
-- David's own categories
INSERT INTO categories (name, type, predefined, owner_id, created_at, updated_at, created_by, updated_by) VALUES ('Savings', 'EXPENSE', FALSE, 2, NOW(), NOW(), 'system', 'system');
INSERT INTO categories (name, type, predefined, owner_id, created_at, updated_at, created_by, updated_by) VALUES ('Rent', 'EXPENSE', FALSE, 2, NOW(), NOW(), 'system', 'system');
INSERT INTO categories (name, type, predefined, owner_id, created_at, updated_at, created_by, updated_by) VALUES ('Salary', 'INCOME', FALSE, 2, NOW(), NOW(), 'system', 'system');

-- Transfer of 10,000 RSD to the EUR savings wallet (10,000 x 0.085 = 850 EUR).
-- The incoming side is inserted first (id 1) so the outgoing side can link to it.
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Received from: Dinar account', 850, 'INCOME', 4, '2025-10-01', FALSE, NULL, NULL, NULL, NULL, 2, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Transferred to: Savings', -10000, 'EXPENSE', 4, '2025-10-01', FALSE, NULL, NULL, NULL, NULL, 1, 1, NOW(), NOW(), 'system', 'system');

INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Salary', 200000, 'INCOME', 6, '2025-09-27', FALSE, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Supermarket', -100, 'EXPENSE', 1, '2025-10-01', FALSE, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Water bill', -200, 'EXPENSE', 2, '2025-10-01', FALSE, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Coffee', -50.5, 'EXPENSE', 3, '2025-10-01', FALSE, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Bakery', -200, 'EXPENSE', 1, '2025-10-01', FALSE, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW(), 'system', 'system');
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Electricity bill', -200, 'EXPENSE', 2, '2025-10-01', FALSE, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW(), 'system', 'system');

-- Monthly recurring rent (its end date has passed, so the scheduler just stops it)
INSERT INTO transactions (name, amount, type, category_id, transaction_date, recurring, frequency, recurring_start_date, recurring_end_date, next_payment_date, wallet_id, linked_transaction_id, created_at, updated_at, created_by, updated_by)
VALUES ('Rent', -2000, 'EXPENSE', 5, '2025-10-01', TRUE, 'MONTHLY', '2025-01-01', '2026-01-01', '2025-11-01', 1, NULL, NOW(), NOW(), 'system', 'system');
