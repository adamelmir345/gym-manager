-- Données de démonstration pour GymManager
-- Les dates sont calculées relativement à la date du jour via SQLite date('now', ...)
-- pour que la démo reste toujours pertinente (actifs, expiration proche, expiré).

-- Compte par défaut : admin / admin123 (SHA-256)
INSERT OR IGNORE INTO utilisateurs (username, password_hash, nom_complet, role) VALUES
    ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Gérant Principal', 'GERANT');

INSERT INTO membres (nom, prenom, email, telephone, date_inscription, statut) VALUES
    ('Dupont',   'Claire',  'claire.dupont@email.fr',   '0612345601', date('now', '-120 days'), 'ACTIF'),
    ('Benali',   'Karim',   'karim.benali@etu.fr',      '0612345602', date('now', '-60 days'),  'ACTIF'),
    ('Martin',   'Lucas',   'lucas.martin@email.fr',    '0612345603', date('now', '-30 days'),  'ACTIF'),
    ('Diallo',   'Aminata', 'aminata.diallo@etu.fr',    '0612345604', date('now', '-200 days'), 'ACTIF'),
    ('Lefevre',  'Sophie',  'sophie.lefevre@email.fr',  '0612345605', date('now', '-300 days'), 'INACTIF');

INSERT INTO abonnements (membre_id, type, date_debut, date_expiration, duree_mois, prix_total, statut) VALUES
    (1, 'STANDARD', date('now', '-1 month'),   date('now', '+2 months'),  3,  119.70, 'ACTIF'),
    (2, 'ETUDIANT', date('now', '-26 days'),   date('now', '+4 days'),    1,  24.90,  'ACTIF'),
    (3, 'STANDARD', date('now', '-1 month'),   date('now', '+11 months'), 12, 478.80, 'ACTIF'),
    (4, 'ETUDIANT', date('now', '-2 months'),  date('now', '-10 days'),   1,  24.90,  'EXPIRE'),
    (5, 'STANDARD', date('now', '-9 months'),  date('now', '-6 months'),  3,  119.70, 'EXPIRE');

INSERT INTO paiements (abonnement_id, membre_id, montant, mode_paiement, date_paiement, libelle) VALUES
    (1, 1, 119.70, 'CB',       datetime('now', '-1 month'),  'Souscription Standard (3 mois)'),
    (2, 2, 24.90,  'ESPECES',  datetime('now', '-26 days'),  'Souscription Étudiant (1 mois)'),
    (3, 3, 478.80, 'VIREMENT', datetime('now', '-1 month'),  'Souscription Standard (12 mois)'),
    (4, 4, 24.90,  'CB',       datetime('now', '-2 months'), 'Souscription Étudiant (1 mois)'),
    (5, 5, 119.70, 'CB',       datetime('now', '-9 months'), 'Souscription Standard (3 mois)');

INSERT INTO presences (membre_id, date_heure, acces_autorise, motif) VALUES
    (1, datetime('now', '-2 days'), 1, 'Accès autorisé'),
    (2, datetime('now', '-1 day'),  1, 'Accès autorisé'),
    (3, datetime('now'),            1, 'Accès autorisé'),
    (4, datetime('now', '-1 day'),  0, 'Abonnement expiré');
