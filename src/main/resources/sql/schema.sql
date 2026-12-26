-- Schéma de la base de données GymManager (SQLite)
-- Encodage UTF-8

CREATE TABLE IF NOT EXISTS utilisateurs (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    username        TEXT    NOT NULL UNIQUE,
    password_hash   TEXT    NOT NULL,
    nom_complet     TEXT    NOT NULL,
    role            TEXT    NOT NULL CHECK (role IN ('GERANT', 'ACCUEIL')) DEFAULT 'ACCUEIL'
);

CREATE TABLE IF NOT EXISTS membres (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    nom              TEXT    NOT NULL,
    prenom           TEXT    NOT NULL,
    email            TEXT    NOT NULL UNIQUE,
    telephone        TEXT,
    date_inscription TEXT    NOT NULL,
    statut           TEXT    NOT NULL CHECK (statut IN ('ACTIF', 'INACTIF')) DEFAULT 'ACTIF'
);

CREATE TABLE IF NOT EXISTS abonnements (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    membre_id       INTEGER NOT NULL,
    type            TEXT    NOT NULL CHECK (type IN ('STANDARD', 'ETUDIANT')),
    date_debut      TEXT    NOT NULL,
    date_expiration TEXT    NOT NULL,
    duree_mois      INTEGER NOT NULL CHECK (duree_mois > 0),
    prix_total      REAL    NOT NULL CHECK (prix_total >= 0),
    statut          TEXT    NOT NULL CHECK (statut IN ('ACTIF', 'EXPIRE', 'ANNULE')) DEFAULT 'ACTIF',
    FOREIGN KEY (membre_id) REFERENCES membres(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS paiements (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    abonnement_id   INTEGER NOT NULL,
    membre_id       INTEGER NOT NULL,
    montant         REAL    NOT NULL CHECK (montant >= 0),
    mode_paiement   TEXT    NOT NULL CHECK (mode_paiement IN ('CB', 'ESPECES', 'VIREMENT')),
    date_paiement   TEXT    NOT NULL,
    libelle         TEXT,
    FOREIGN KEY (abonnement_id) REFERENCES abonnements(id) ON DELETE CASCADE,
    FOREIGN KEY (membre_id) REFERENCES membres(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS presences (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    membre_id       INTEGER NOT NULL,
    date_heure      TEXT    NOT NULL,
    acces_autorise  INTEGER NOT NULL CHECK (acces_autorise IN (0, 1)),
    motif           TEXT,
    FOREIGN KEY (membre_id) REFERENCES membres(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_membres_nom ON membres(nom, prenom);
CREATE INDEX IF NOT EXISTS idx_abonnements_membre ON abonnements(membre_id);
CREATE INDEX IF NOT EXISTS idx_abonnements_expiration ON abonnements(date_expiration);
CREATE INDEX IF NOT EXISTS idx_paiements_date ON paiements(date_paiement);
CREATE INDEX IF NOT EXISTS idx_presences_date ON presences(date_heure);
