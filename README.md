# GymManager

Application Java (Java 17 + Maven + SQLite JDBC) de gestion d'une salle de sport et de ses abonnements, avec **interface graphique Swing** (et mode console optionnel via `--cli`).  
Projet calibré pour un binôme/trinôme étudiant : architecture en couches légère, POO claire, tests JUnit 5, aucune infrastructure complexe.

## Fonctionnalités (MVP)

1. **Gestion des membres** : ajout, liste, recherche (nom/prénom/email), modification, désactivation logique (`INACTIF`) et réactivation (`ACTIF`).
2. **Gestion des abonnements** :
   - Formules **Standard** (39,90 EUR/mois) et **Étudiant** (24,90 EUR/mois).
   - Calcul automatique de la date d'expiration et du prix total.
   - Renouvellement intelligent (prolonge depuis l'expiration si actif, ou depuis aujourd'hui si expiré).
   - Annulation et rafraîchissement automatique des statuts expirés.
3. **Passages & contrôle d'accès** : vérification automatique que le membre est actif et possède un abonnement valide à la date du jour, avec historisation (`AUTORISE` / `REFUSE` + motif).
4. **Tableau de bord console** : membres actifs/inactifs, abonnements actifs/expirés, passages du jour, revenus estimés et alertes d'expirations proches (≤ 7 jours).
5. **Exports CSV** : génération de `exports/membres.csv` et `exports/abonnements.csv` (UTF-8, séparateur `;` compatible Excel).

## Architecture du projet

```text
java_project/
├── pom.xml
├── README.md
├── docs/
│   └── EQUIPE_ET_GIT.md
└── src/
    ├── main/
    │   ├── java/com/gymmanager/
    │   │   ├── Main.java
    │   │   ├── model/       # Membre, Abonnement (+ Standard/Etudiant), TypeAbonnement, Presence...
    │   │   ├── exception/   # GymException, ValidationException, MembreIntrouvableException...
    │   │   ├── dao/         # DatabaseManager + DAO JDBC (MembreDao, AbonnementDao, PresenceDao)
    │   │   ├── service/     # Règles métier + TableauDeBordService + ExportCsvService
    │   │   └── ui/          # ConsoleUI + SaisieUtil
    │   └── resources/sql/
    │       ├── schema.sql   # Création des tables SQLite
    │       └── seed.sql     # Données de démonstration (dates relatives à aujourd'hui)
    └── test/java/com/gymmanager/service/
        ├── MembreServiceTest.java
        ├── AbonnementServiceTest.java
        └── PresenceServiceTest.java
```

## Prérequis

- **Java 17+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- Aucun serveur de base de données à installer : **SQLite** est embarqué dans le projet (`data/gym.db`).

## Lancer le projet en local

```bash
# Compiler et exécuter les tests unitaires
mvn test

# Lancer l'application graphique (compte démo : admin / admin123)
mvn exec:java

# Construire un JAR exécutable autonome
mvn package
java -jar target/gym-manager-1.0.0.jar
```

> Au premier lancement, le fichier `data/gym.db` est créé automatiquement à partir de `schema.sql` et pré-rempli avec `seed.sql` (5 membres, 5 abonnements dont 1 qui expire sous 4 jours et 1 expiré, 4 passages).  
> Pour réinitialiser la base de démo, supprimez simplement `data/gym.db` puis relancez `mvn exec:java`.

## Scénario rapide de démonstration (2 min)

1. Ouvrir **4. Tableau de bord** : montrer les membres actifs, l'alerte d'expiration proche (membre `#2`, Karim Benali) et les revenus.
2. Ouvrir **3. Passages & contrôle d'accès -> 1. Enregistrer un passage** :
   - Tester `#1` (Claire Dupont) → **AUTORISÉ**.
   - Tester `#4` (Aminata Diallo, abonnement expiré) → **REFUSÉ**.
   - Tester `#5` (Sophie Lefevre, membre inactif) → **REFUSÉ**.
3. Ouvrir **2. Gestion des abonnements -> 4. Renouveler** sur l'abonnement `#4` (1 mois), puis retester son passage → **AUTORISÉ**.
4. Ouvrir **5. Exports CSV** et montrer le fichier `exports/abonnements.csv` généré.

## Organisation de l'équipe

Voir [docs/EQUIPE_ET_GIT.md](docs/EQUIPE_ET_GIT.md) pour la répartition des tâches et la stratégie de branches Git.
