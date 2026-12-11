CREATE TABLE utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identifiant VARCHAR(60) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    `role` VARCHAR(10) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_utilisateur_role CHECK (`role` IN ('ADMIN', 'AGENT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE candidat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    cin VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(254),
    telephone VARCHAR(30),
    date_inscription DATE NOT NULL,
    statut VARCHAR(10) NOT NULL DEFAULT 'ACTIF',
    nb_lecons_forfait INT NOT NULL,
    CONSTRAINT chk_candidat_statut CHECK (statut IN ('ACTIF', 'INACTIF')),
    CONSTRAINT chk_candidat_forfait CHECK (nb_lecons_forfait >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE moniteur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(254),
    telephone VARCHAR(30),
    actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE seance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    moniteur_id BIGINT NOT NULL,
    debut DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    statut VARCHAR(12) NOT NULL,
    notes VARCHAR(255),
    CONSTRAINT chk_seance_statut
        CHECK (statut IN ('PLANIFIEE', 'TERMINEE', 'ANNULEE')),
    CONSTRAINT chk_seance_duree CHECK (fin > debut),
    CONSTRAINT fk_seance_candidat FOREIGN KEY (candidat_id)
        REFERENCES candidat (id) ON DELETE RESTRICT,
    CONSTRAINT fk_seance_moniteur FOREIGN KEY (moniteur_id)
        REFERENCES moniteur (id) ON DELETE RESTRICT,
    INDEX idx_seance_candidat (candidat_id, statut, debut),
    INDEX idx_seance_moniteur (moniteur_id, statut, debut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;