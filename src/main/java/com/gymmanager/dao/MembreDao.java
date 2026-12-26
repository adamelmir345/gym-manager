package com.gymmanager.dao;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Membre;
import com.gymmanager.model.StatutMembre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Accès aux données JDBC pour la table membres.
 */
public class MembreDao {

    private final DatabaseManager db;

    public MembreDao(DatabaseManager db) {
        this.db = db;
    }

    public Membre creer(Membre membre) {
        String sql = """
                INSERT INTO membres (nom, prenom, email, telephone, date_inscription, statut)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, membre.getNom());
            ps.setString(2, membre.getPrenom());
            ps.setString(3, membre.getEmail());
            ps.setString(4, membre.getTelephone());
            ps.setString(5, membre.getDateInscription().toString());
            ps.setString(6, membre.getStatut().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    membre.setId(keys.getInt(1));
                }
            }
            return membre;
        } catch (SQLException e) {
            throw new GymException("Impossible d'ajouter le membre (email déjà utilisé ?) : " + e.getMessage(), e);
        }
    }

    public Optional<Membre> trouverParId(int id) {
        String sql = "SELECT * FROM membres WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapper(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la recherche du membre #" + id, e);
        }
    }

    public Optional<Membre> trouverParEmail(String email) {
        String sql = "SELECT * FROM membres WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapper(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la recherche par email.", e);
        }
    }

    public List<Membre> listerTous() {
        String sql = "SELECT * FROM membres ORDER BY id ASC";
        List<Membre> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapper(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la lecture des membres.", e);
        }
    }

    public List<Membre> rechercher(String motCle) {
        String sql = """
                SELECT * FROM membres
                WHERE LOWER(nom) LIKE LOWER(?)
                   OR LOWER(prenom) LIKE LOWER(?)
                   OR LOWER(email) LIKE LOWER(?)
                ORDER BY nom ASC, prenom ASC
                """;
        String motif = "%" + motCle + "%";
        List<Membre> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapper(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la recherche des membres.", e);
        }
    }

    public void mettreAJour(Membre membre) {
        String sql = """
                UPDATE membres
                SET nom = ?, prenom = ?, email = ?, telephone = ?, statut = ?
                WHERE id = ?
                """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, membre.getNom());
            ps.setString(2, membre.getPrenom());
            ps.setString(3, membre.getEmail());
            ps.setString(4, membre.getTelephone());
            ps.setString(5, membre.getStatut().name());
            ps.setInt(6, membre.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GymException("Impossible de mettre à jour le membre #" + membre.getId() + " : " + e.getMessage(), e);
        }
    }

    public void changerStatut(int id, StatutMembre statut) {
        String sql = "UPDATE membres SET statut = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GymException("Impossible de changer le statut du membre #" + id, e);
        }
    }

    private Membre mapper(ResultSet rs) throws SQLException {
        return new Membre(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("email"),
                rs.getString("telephone"),
                LocalDate.parse(rs.getString("date_inscription")),
                StatutMembre.valueOf(rs.getString("statut"))
        );
    }
}
