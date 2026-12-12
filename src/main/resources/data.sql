INSERT INTO branch (branch_code, branch_name, city) VALUES
    ('0101', 'Bintaro Sektor 7',   'Tangerang Selatan'),
    ('0102', 'Gading Serpong',     'Tangerang'),
    ('0201', 'Sudirman',           'Jakarta Pusat'),
    ('0301', 'Palembang Sudirman', 'Palembang')
ON CONFLICT (branch_code) DO NOTHING;

INSERT INTO savings_account
    (account_number, customer_name, branch_code, savings_type, initial_deposit, opened_at, active) VALUES
    ('1000000001', 'Andi Prasetyo',   '0101', 'REGULAR',   500000.00, '2026-11-03', TRUE),
    ('1000000002', 'Rina Kusumawati', '0101', 'PAYROLL',  1000000.00, '2026-11-18', TRUE),
    ('1000000004', 'Budi Santoso',    '0102', 'BUSINESS', 5000000.00, '2026-11-09', TRUE),
    ('1000000005', 'Siti Rahayu',     '0201', 'PAYROLL',  1500000.00, '2026-11-21', TRUE),
    ('1000000007', 'Maya Anggraini',  '0201', 'BUSINESS', 7500000.00, '2026-12-05', TRUE),
    ('1000000008', 'Hendra Wijaya',   '0301', 'REGULAR',   200000.00, '2026-10-14', TRUE),
    ('1000000010', 'Rizky Ramadhan',  '0301', 'REGULAR',   150000.00, '2026-09-30', FALSE)
ON CONFLICT (account_number) DO NOTHING;