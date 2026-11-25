START TRANSACTION;

INSERT INTO utilisateur (identifiant, mot_de_passe_hash, `role`) VALUES
    ('admin_demo', 'PBKDF2WithHmacSHA256$600000$W4PKE9nKyMB6CI6P5psALA==$TkiNyW07bcG3WKyp5Y572hdDXQ5zbBF//MzxBNb2aOs=', 'ADMIN'),
    ('agent_demo', 'PBKDF2WithHmacSHA256$600000$hKR8VwngEqEdP+qZDV/52A==$MeZYj4T4sSQu4yyni2+fsPpzdiOl7K/fulKi8sWbJ7Y=', 'AGENT');

INSERT INTO candidat
    (id, nom, prenom, cin, email, date_inscription, statut, nb_lecons_forfait)
VALUES
    (1,  'Demo', 'Amal',    'ZZ990001', 'amal@example.com',    '2026-11-01', 'ACTIF', 10),
    (2,  'Demo', 'Yasmine', 'ZZ990002', 'yasmine@example.com', '2026-11-02', 'ACTIF', 10),
    (3,  'Demo', 'Nour',    'ZZ990003', 'nour@example.com',    '2026-11-03', 'ACTIF', 12),
    (4,  'Demo', 'Sami',    'ZZ990004', 'sami@example.com',    '2026-11-04', 'ACTIF', 8),
    (5,  'Demo', 'Imane',   'ZZ990005', 'imane@example.com',   '2026-11-05', 'ACTIF', 10),
    (6,  'Demo', 'Salma',   'ZZ990006', 'salma@example.com',   '2026-11-06', 'ACTIF', 15),
    (7,  'Demo', 'Rayan',   'ZZ990007', 'rayan@example.com',   '2026-11-07', 'ACTIF', 6),
    (8,  'Demo', 'Lina',    'ZZ990008', 'lina@example.com',    '2026-11-08', 'ACTIF', 10),
    (9,  'Demo', 'Anas',    'ZZ990009', 'anas@example.com',    '2026-11-09', 'INACTIF', 10),
    (10, 'Demo', 'Meryem',  'ZZ990010', 'meryem@example.com',  '2026-11-10', 'INACTIF', 8);

INSERT INTO moniteur (id, nom, prenom, actif) VALUES
    (1,  'Test', 'Adil',    TRUE),
    (2,  'Test', 'Hicham',  TRUE),
    (3,  'Test', 'Nadia',   TRUE),
    (4,  'Test', 'Samira',  TRUE),
    (5,  'Test', 'Karim',   TRUE),
    (6,  'Test', 'Mehdi',   TRUE),
    (7,  'Test', 'Leila',   TRUE),
    (8,  'Test', 'Sofiane', TRUE),
    (9,  'Test', 'Khadija', FALSE),
    (10, 'Test', 'Youssef', FALSE);

INSERT INTO seance (candidat_id, moniteur_id, debut, fin, statut) VALUES
    (1, 1, '2026-11-18 09:00:00', '2026-11-18 10:00:00', 'TERMINEE'),
    (1, 1, '2026-11-19 09:00:00', '2026-11-19 10:00:00', 'TERMINEE'),
    (1, 1, '2026-11-20 09:00:00', '2026-11-20 10:00:00', 'TERMINEE'),
    (1, 1, '2026-11-21 09:00:00', '2026-11-21 10:00:00', 'TERMINEE'),
    (1, 1, '2026-11-22 09:00:00', '2026-11-22 10:00:00', 'TERMINEE'),
    (1, 1, '2026-11-23 09:00:00', '2026-11-23 10:00:00', 'TERMINEE'),
    (1, 1, '2026-12-01 09:00:00', '2026-12-01 10:00:00', 'PLANIFIEE'),
    (1, 1, '2026-12-02 09:00:00', '2026-12-02 10:00:00', 'PLANIFIEE'),
    (1, 1, '2026-12-03 09:00:00', '2026-12-03 10:00:00', 'PLANIFIEE'),
    (1, 1, '2026-12-04 08:00:00', '2026-12-04 09:00:00', 'ANNULEE'),
    (2, 2, '2026-12-04 09:00:00', '2026-12-04 10:00:00', 'PLANIFIEE');

INSERT INTO seance (candidat_id, moniteur_id, debut, fin, statut, notes) VALUES
    (3, 3, '2026-12-04 10:00:00', '2026-12-04 11:00:00', 'PLANIFIEE', 'Conduite en ville'),
    (4, 4, '2026-12-04 11:00:00', '2026-12-04 12:00:00', 'PLANIFIEE', 'Manoeuvres');    

COMMIT;