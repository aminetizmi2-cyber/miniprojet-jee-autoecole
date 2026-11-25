START TRANSACTION;

INSERT INTO utilisateur (identifiant, mot_de_passe_hash, `role`) VALUES
    ('admin_demo', 'PBKDF2WithHmacSHA256$600000$W4PKE9nKyMB6CI6P5psALA==$TkiNyW07bcG3WKyp5Y572hdDXQ5zbBF//MzxBNb2aOs=', 'ADMIN'),
    ('agent_demo', 'PBKDF2WithHmacSHA256$600000$hKR8VwngEqEdP+qZDV/52A==$MeZYj4T4sSQu4yyni2+fsPpzdiOl7K/fulKi8sWbJ7Y=', 'AGENT');

INSERT INTO candidat (id, nom, prenom, cin, active, nb_lecons_forfait) VALUES
    (1,  'Demo', 'Amal',    'ZZ990001', TRUE,  10),
    (2,  'Demo', 'Yasmine', 'ZZ990002', TRUE,  10),
    (3,  'Demo', 'Nour',    'ZZ990003', TRUE,  12),
    (4,  'Demo', 'Sami',    'ZZ990004', TRUE,   8),
    (5,  'Demo', 'Imane',   'ZZ990005', TRUE,  10),
    (6,  'Demo', 'Salma',   'ZZ990006', TRUE,  15),
    (7,  'Demo', 'Rayan',   'ZZ990007', TRUE,   6),
    (8,  'Demo', 'Lina',    'ZZ990008', TRUE,  10),
    (9,  'Demo', 'Anas',    'ZZ990009', FALSE, 10),
    (10, 'Demo', 'Meryem',  'ZZ990010', FALSE,  8);

INSERT INTO moniteur (id, nom, prenom, active) VALUES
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

COMMIT;