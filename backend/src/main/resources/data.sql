-- Seed fixtures. name_key is the lowercase form of name, used for
-- case-insensitive literal-prefix search and stable sorting.
INSERT INTO product (id, name, name_key, category, price_cents, active) VALUES
    ('FIX-001', 'Alpha Drill',    'alpha drill',    'TOOLS',       10000, TRUE),
    ('FIX-002', 'Alpha Drill',    'alpha drill',    'TOOLS',       11000, TRUE),
    ('FIX-003', 'Alpha Driver',   'alpha driver',   'TOOLS',        9000, TRUE),
    ('FIX-004', 'Alpha Hidden',   'alpha hidden',   'TOOLS',        8000, FALSE),
    ('FIX-005', 'A+B Adapter',    'a+b adapter',    'ELECTRONICS',  2500, TRUE),
    ('FIX-006', 'AB Adapter',     'ab adapter',     'ELECTRONICS',  2000, TRUE),
    ('FIX-007', 'Alpha Notebook', 'alpha notebook', 'OFFICE',       1500, TRUE);
