package com.gymmanager.dao;

import com.gymmanager.exception.GymException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Gère la connexion JDBC SQLite et l'initialisation transactionnelle du schéma SQL.
 */
public class DatabaseManager {

    public static final String DEFAULT_DB_PATH = "data/gym.db";
    private final String jdbcUrl;

    public DatabaseManager() {
        this("jdbc:sqlite:" + DEFAULT_DB_PATH);
        assurerDossierData(Path.of(DEFAULT_DB_PATH));
    }

    public DatabaseManager(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    private void assurerDossierData(Path dbPath) {
        try {
            Path parent = dbPath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new GymException("Impossible de créer le dossier de données : " + e.getMessage(), e);
        }
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Crée les tables si elles n'existent pas, garantit le compte admin par défaut,
     * charge seed.sql si la base est vide, et rattrape les paiements de démo si la
     * table paiements est encore vide sur une ancienne base.
     */
    public void initialiser(boolean chargerSeed) {
        executerScriptRessource("/sql/schema.sql");
        assurerCompteAdminParDefaut();
        if (chargerSeed) {
            if (tableEstVide("membres")) {
                executerScriptRessource("/sql/seed.sql");
            } else if (tableEstVide("paiements") && !tableEstVide("abonnements")) {
                rattraperPaiementsDepuisAbonnements();
            }
        }
    }

    private void assurerCompteAdminParDefaut() {
        String sql = """
                INSERT OR IGNORE INTO utilisateurs (username, password_hash, nom_complet, role)
                VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Gérant Principal', 'GERANT')
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new GymException("Erreur lors de l'initialisation du compte administrateur.", e);
        }
    }

    private void rattraperPaiementsDepuisAbonnements() {
        String sql = """
                INSERT INTO paiements (abonnement_id, membre_id, montant, mode_paiement, date_paiement, libelle)
                SELECT id, membre_id, prix_total, 'CB', date_debut || ' 10:00:00',
                       'Souscription ' || CASE WHEN type = 'ETUDIANT' THEN 'Étudiant' ELSE 'Standard' END
                       || ' (' || duree_mois || ' mois)'
                FROM abonnements
                WHERE statut != 'ANNULE'
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la migration des paiements : " + e.getMessage(), e);
        }
    }

    private boolean tableEstVide(String nomTable) {
        String sql = "SELECT COUNT(*) FROM " + nomTable;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() && rs.getInt(1) == 0;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la vérification de la table " + nomTable + " : " + e.getMessage(), e);
        }
    }

    private void executerScriptRessource(String resourcePath) {
        String contenu = lireRessource(resourcePath);
        String[] instructions = contenu.split(";");
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                for (String brute : instructions) {
                    String nettoyee = retirerCommentaires(brute).trim();
                    if (!nettoyee.isEmpty()) {
                        stmt.execute(nettoyee);
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new GymException("Erreur SQL dans " + resourcePath + " : " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new GymException("Erreur connexion SQL dans " + resourcePath + " : " + e.getMessage(), e);
        }
    }

    private String retirerCommentaires(String sql) {
        return sql.lines()
                .filter(ligne -> !ligne.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));
    }

    private String lireRessource(String resourcePath) {
        try (InputStream is = DatabaseManager.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new GymException("Script SQL introuvable : " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new GymException("Lecture impossible du script " + resourcePath, e);
        }
    }
}
