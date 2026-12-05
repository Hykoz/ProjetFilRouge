-- Base de données de la gestion de flotte automobile
-- A lancer avec un compte administrateur : mysql -u root -p < bdd/flotte.sql

DROP DATABASE IF EXISTS flotte;
CREATE DATABASE flotte CHARACTER SET utf8mb4;
USE flotte;

CREATE TABLE vehicule (
    immatriculation VARCHAR(9) PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    marque VARCHAR(50) NOT NULL,
    modele VARCHAR(50) NOT NULL,
    kilometrage INT NOT NULL,
    etat VARCHAR(20) NOT NULL,
    collaborateur VARCHAR(100),
    nb_places INT,
    charge_max INT
);

CREATE TABLE intervention (
    id INT AUTO_INCREMENT PRIMARY KEY,
    immatriculation VARCHAR(9) NOT NULL,
    date_intervention VARCHAR(10) NOT NULL,
    type_intervention VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    cout DECIMAL(8,2) NOT NULL,
    kilometrage INT NOT NULL,
    FOREIGN KEY (immatriculation) REFERENCES vehicule(immatriculation) ON DELETE CASCADE
);

-- compte utilisé par l'application
CREATE USER IF NOT EXISTS 'flotte_app'@'localhost' IDENTIFIED BY 'flotte2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON flotte.* TO 'flotte_app'@'localhost';

-- jeu de données de départ
INSERT INTO vehicule VALUES ('AB-123-CD', 'Voiture', 'Renault', 'Clio', 45200, 'Disponible', NULL, 5, NULL);
INSERT INTO vehicule VALUES ('EF-456-GH', 'Voiture', 'Peugeot', '308', 78900, 'En mission', 'Sophie Martin', 5, NULL);
INSERT INTO vehicule VALUES ('IJ-789-KL', 'Utilitaire', 'Citroën', 'Jumpy', 120500, 'En entretien', NULL, NULL, 1200);
INSERT INTO vehicule VALUES ('MN-012-OP', 'Utilitaire', 'Renault', 'Master', 98000, 'Disponible', NULL, NULL, 1500);

INSERT INTO intervention (immatriculation, date_intervention, type_intervention, description, cout, kilometrage)
VALUES ('AB-123-CD', '15/03/2026', 'Vidange', 'Vidange + filtre à huile', 89.90, 40100);
INSERT INTO intervention (immatriculation, date_intervention, type_intervention, description, cout, kilometrage)
VALUES ('AB-123-CD', '02/09/2026', 'Pneus', 'Remplacement des 2 pneus avant', 240.00, 45000);
INSERT INTO intervention (immatriculation, date_intervention, type_intervention, description, cout, kilometrage)
VALUES ('IJ-789-KL', '20/11/2026', 'Révision', 'Révision des 120 000 km', 410.50, 120500);
