-- =====================================================================
-- Use case 8.7 Placement History : insert_data.sql
-- Order matters (FKs already exist): organisations + offers before students.
--
-- Data story: every student belongs to the batch that PASSED OUT IN 2026.
--   * M.Tech / M.Sc (2 years) joined in 2024, iM.Tech (5 years) joined in 2021
--   * Campus placement season 2025-26 (applications Sep 2025 - Feb 2026)
--   * Placed students joined their companies from July 2026 and are now alumni
--
-- !! Replace the two Gmail placeholders with your REAL, DIFFERENT accounts:
--    your.outreach.account@gmail.com  -> ADMIN       (Outreach employee)
--    your.student.account@gmail.com   -> NORMAL USER (student)
-- =====================================================================

INSERT INTO departments (name, capacity) VALUES
 ('Admin',    10),
 ('Faculty',  50),
 ('Accounts', 10),
 ('Outreach', 10);

INSERT INTO employees (first_name, last_name, email, title, department) VALUES
 ('Outreach', 'Officer', 'your.outreach.account@gmail.com', 'Placement Head',    4),
 ('Neha',     'Kapoor',  'neha.kapoor@example.com',         'Placement Officer', 4),
 ('Ravi',     'Iyer',    'ravi.iyer@example.com',           'Accountant',        3);  -- not Outreach => login rejected

-- batch = year of admission; all of these batches graduate in 2026
INSERT INTO domains (program, batch, capacity, qualification) VALUES
 ('M.Tech CSE',  '2024', 120, 'B.Tech'),   -- 1
 ('M.Tech ECE',  '2024',  60, 'B.Tech'),   -- 2
 ('iM.Tech CSE', '2021', 120, '12th'),     -- 3
 ('iM.Tech ECE', '2021',  60, '12th'),     -- 4
 ('M.Sc DT',     '2024',  40, 'B.Sc');     -- 5

INSERT INTO organisations (name, address) VALUES
 ('Acme Systems',     'Bengaluru'),   -- 1
 ('Nimbus Analytics', 'Hyderabad'),   -- 2
 ('Quanta Chips',     'Bengaluru'),   -- 3
 ('Orbit Fintech',    'Pune'),        -- 4
 ('Zenith Labs',      'Chennai');     -- 5 (no offers, no alumni: empty state)

INSERT INTO placement (organisation, profile, description, intake, minimum_grade) VALUES
 (1, 'Software Engineer', 'Campus hiring 2025-26', 3, 7.50),   -- 1
 (1, 'Data Engineer',     'Campus hiring 2025-26', 2, 7.00),   -- 2
 (2, 'Data Analyst',      'Campus hiring 2025-26', 2, NULL),   -- 3 (no minimum grade)
 (2, 'ML Engineer',       'Campus hiring 2025-26', 2, 8.00),   -- 4
 (3, 'VLSI Engineer',     'Campus hiring 2025-26', 2, 7.50),   -- 5
 (4, 'Backend Engineer',  'Campus hiring 2025-26', 2, 8.00);   -- 6

-- All students graduate in 2026. placement_id = the final offer they accepted (NULL = unplaced).
INSERT INTO students (roll_number, first_name, last_name, email, cgpa, graduation_year, domain, placement_id) VALUES
 ('MT2026047',  'Kunal',   'Yadav',    'your.student.account@gmail.com', 8.30, 2026, 1, NULL),  -- 1
 ('MT2024002',  'Rahul',   'Sharma',   'rahul@example.com',              8.70, 2026, 1, 4),     -- 2
 ('MT2024003',  'Priya',   'Nair',     'priya@example.com',              7.40, 2026, 1, NULL),  -- 3
 ('MT2024004',  'Karan',   'Mehta',    'karan.mehta@example.com',        8.40, 2026, 1, 1),     -- 4
 ('MT2024005',  'Sneha',   'Pillai',   'sneha.pillai@example.com',       8.10, 2026, 1, 3),     -- 5
 ('MT2024006',  'Vikram',  'Joshi',    'vikram.joshi@example.com',       7.20, 2026, 1, NULL),  -- 6
 ('MTE2024001', 'Ananya',  'Rao',      'ananya.rao@example.com',         8.60, 2026, 2, 6),     -- 7
 ('MTE2024002', 'Rohit',   'Verma',    'rohit.verma@example.com',        7.80, 2026, 2, 1),     -- 8
 ('MTE2024003', 'Divya',   'Menon',    'divya.menon@example.com',        6.90, 2026, 2, NULL),  -- 9
 ('IMT2021001', 'Aditya',  'Kulkarni', 'aditya.kulkarni@example.com',    8.90, 2026, 3, 2),     -- 10
 ('IMT2021002', 'Meera',   'Iyer',     'meera.iyer@example.com',         7.60, 2026, 3, NULL),  -- 11
 ('IMT2021003', 'Arjun',   'Das',      'arjun.das@example.com',          7.90, 2026, 4, 5),     -- 12
 ('IMT2021004', 'Kavya',   'Reddy',    'kavya.reddy@example.com',        7.10, 2026, 4, NULL),  -- 13
 ('MS2024001',  'Farhan',  'Ali',      'farhan.ali@example.com',         7.50, 2026, 5, NULL),  -- 14
 ('MS2024002',  'Isha',    'Gupta',    'isha.gupta@example.com',         8.20, 2026, 5, NULL);  -- 15

-- Application log (placement season 2025-26).
-- Rule: students.placement_id = X  <=>  a SELECTED row for (X, student).
INSERT INTO placement_student (placement_id, student_id, cv_application, acceptance, date) VALUES
 (1,  4, 'cv/MT2024004.pdf',  'SELECTED', '2025-09-15'),
 (1,  8, 'cv/MTE2024002.pdf', 'SELECTED', '2025-09-15'),
 (1,  3, 'cv/MT2024003.pdf',  'REJECTED', '2025-09-15'),
 (1,  6, 'cv/MT2024006.pdf',  'REJECTED', '2025-09-15'),
 (1,  1, 'cv/MT2026047.pdf',  'REJECTED', '2025-09-15'),
 (5, 12, 'cv/IMT2021003.pdf', 'SELECTED', '2025-09-30'),
 (5, 13, 'cv/IMT2021004.pdf', 'REJECTED', '2025-09-30'),
 (5,  9, 'cv/MTE2024003.pdf', 'REJECTED', '2025-09-30'),
 (2, 10, 'cv/IMT2021001.pdf', 'SELECTED', '2025-10-06'),
 (2, 11, 'cv/IMT2021002.pdf', 'REJECTED', '2025-10-06'),
 (3,  5, 'cv/MT2024005.pdf',  'SELECTED', '2025-10-20'),
 (3, 14, 'cv/MS2024001.pdf',  'REJECTED', '2025-10-20'),
 (4,  2, 'cv/MT2024002.pdf',  'SELECTED', '2025-11-10'),
 (4,  1, 'cv/MT2026047.pdf',  'APPLIED',  '2025-11-10'),
 (4,  3, 'cv/MT2024003.pdf',  'REJECTED', '2025-11-10'),
 (6,  7, 'cv/MTE2024001.pdf', 'SELECTED', '2025-12-01'),
 (6,  8, 'cv/MTE2024002.pdf', 'REJECTED', '2025-12-01');   -- Rohit: rejected by Orbit, selected by Acme

-- 2026 graduates who registered as alumni
INSERT INTO alumni (student_id, email, contact_number) VALUES
 (4,  'karan.m@example.org',   '9876500001'),   -- 1
 (5,  'sneha.p@example.org',   '9876500002'),   -- 2
 (6,  'vikram.j@example.org',  '9876500003'),   -- 3
 (7,  'ananya.r@example.org',  '9876500004'),   -- 4
 (8,  'rohit.v@example.org',   '9876500005'),   -- 5
 (12, 'arjun.d@example.org',   '9876500006'),   -- 6
 (10, 'aditya.k@example.org',  '9876500007');   -- 7

INSERT INTO alumni_organisation (organisation, alumni_id, position, joining_date, leaving_date) VALUES
 (1, 1, 'Software Engineer', '2026-07-01', '2026-10-31'),  -- Karan joined Acme from campus, LEFT in Oct 2026
 (4, 1, 'Backend Engineer',  '2026-11-16', NULL),          -- Karan now at Orbit
 (2, 2, 'Data Analyst',      '2026-07-06', NULL),
 (4, 3, 'Backend Developer', '2026-08-03', NULL),          -- Vikram: unplaced on campus, joined Orbit off-campus
 (4, 4, 'Backend Engineer',  '2026-07-01', NULL),
 (1, 5, 'Software Engineer', '2026-07-01', NULL),
 (3, 6, 'VLSI Engineer',     '2026-07-13', NULL),
 (1, 7, 'Data Engineer',     '2026-07-01', NULL);
