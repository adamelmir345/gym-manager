package com.gymmanager.dao;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.StatutAbonnement;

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
 * Accès aux données JDBC pour la table abonnements.
 */
public class AbonnementDao {

    private final DatabaseManager db;

    public AbonnementDao(DatabaseManager db) {
        this.db = db;
    }

    public Abonnement creer(Abonnement abonnement) {
        String sql = """
                INSERT INTO abonnements (membre_id, type, date_debut, date_expiration, duree_mois, prix_total, statut)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, abonnement.getMembreId());
            ps.setString(2, abonnement.getCodeType());
            ps.setString(3, abonnement.getDateDebut().toString());
            ps.setString(4, abonnement.getDateExpiration().toString());
            ps.setInt(5, abonnement.getDureeMois());
            ps.setDouble(6, abonnement.getPrixTotal());
            ps.setString(7, abonnement.getStatut().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    abonnement.setId(keys.getInt(1));
                }
            }
            return abonnement;
        } catch (SQLException e) {
            throw new GymException("Impossible de créer l'abonnement : " + e.getMessage(), e);
        }
    }

    public Optional<Abonnement> trouverParId(int id) {
        String sql = "SELECT * FROM abonnements WHERE id = ?";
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
            throw new GymException("Erreur lors de la recherche de l'abonnement #" + id, e);
        }
    }

    public List<Abonnement> listerTous() {
        String sql = "SELECT * FROM abonnements ORDER BY date_expiration DESC, id DESC";
        List<Abonnement> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapper(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la lecture des abonnements.", e);
        }
    }

    public List<Abonnement> listerParMembre(int membreId) {
        String sql = "SELECT * FROM abonnements WHERE membre_id = ? ORDER BY date_expiration DESC, id DESC";
        List<Abonnement> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, membreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapper(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la lecture des abonnements du membre #" + membreId, e);
        }
    }

    public void mettreAJour(Abonnement abonnement) {
        String sql = """
                UPDATE abonnements
                SET date_debut = ?, date_expiration = ?, duree_mois = ?, prix_total = ?, statut = ?
                WHERE id = ?
                """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, abonnement.getDateDebut().toString());
            ps.setString(2, abonnement.getDateExpiration().toString());
            ps.setInt(3, abonnement.getDureeMois());
            ps.setDouble(4, abonnement.getPrixTotal());
            ps.setString(5, abonnement.getStatut().name());
            ps.setInt(6, abonnement.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GymException("Impossible de mettre à jour l'abonnement #" + abonnement.getId(), e);
        }
    }

    public void marquerExpiresAvant(LocalDate date) {
        String sql = "UPDATE abonnements SET statut = 'EXPIRE' WHERE statut = 'ACTIF' AND date_expiration < ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GymException("Impossible de rafraîchir les abonnements expirés.", e);
        }
    }

    private Abonnement mapper(ResultSet rs) throws SQLException {
        return Abonnement.reconstruire(
                rs.getInt("id"),
                rs.getInt("membre_id"),
                rs.getString("type"),
                LocalDate.parse(rs.getString("date_debut")),
                LocalDate.parse(rs.getString("date_expiration")),
                rs.getInt("duree_mois"),
                rs.getDouble("prix_total"),
                StatutAbonnement.valueOf(rs.getString("statut"))
        );
    }
}
