CREATE TABLE utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identifiant VARCHAR(80) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    `role` ENUM('ADMIN', 'AGENT') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE candidat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    cin VARCHAR(20) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    nb_lecons_forfait INT NOT NULL,
    CONSTRAINT chk_candidat_forfait CHECK (nb_lecons_forfait >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE moniteur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE seance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidat_id BIGINT NOT NULL,
    moniteur_id BIGINT NOT NULL,
    debut DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    statut ENUM('PLANIFIEE', 'TERMINEE', 'ANNULEE') NOT NULL,
    CONSTRAINT chk_seance_duree CHECK (fin > debut),
    CONSTRAINT fk_seance_candidat FOREIGN KEY (candidat_id)
        REFERENCES candidat (id) ON DELETE RESTRICT,
    CONSTRAINT fk_seance_moniteur FOREIGN KEY (moniteur_id)
        REFERENCES moniteur (id) ON DELETE RESTRICT,
    INDEX idx_seance_candidat (candidat_id, statut, debut),
    INDEX idx_seance_moniteur (moniteur_id, statut, debut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;