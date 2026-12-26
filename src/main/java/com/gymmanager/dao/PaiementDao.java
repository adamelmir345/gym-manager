package com.gymmanager.dao;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.ModePaiement;
import com.gymmanager.model.Paiement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données JDBC pour la table paiements.
 */
public class PaiementDao {

    private static final DateTimeFormatter SQLITE_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DatabaseManager db;

    public PaiementDao(DatabaseManager db) {
        this.db = db;
    }

    public Paiement enregistrer(Paiement paiement) {
        String sql = """
                INSERT INTO paiements (abonnement_id, membre_id, montant, mode_paiement, date_paiement, libelle)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, paiement.getAbonnementId());
            ps.setInt(2, paiement.getMembreId());
            ps.setDouble(3, paiement.getMontant());
            ps.setString(4, paiement.getModePaiement().name());
            ps.setString(5, paiement.getDatePaiement().format(SQLITE_DT));
            ps.setString(6, paiement.getLibelle());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    paiement.setId(keys.getInt(1));
                }
            }
            return paiement;
        } catch (SQLException e) {
            throw new GymException("Impossible d'enregistrer le paiement : " + e.getMessage(), e);
        }
    }

    public List<Paiement> listerTous() {
        String sql = "SELECT * FROM paiements ORDER BY date_paiement DESC, id DESC";
        List<Paiement> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String brute = rs.getString("date_paiement");
                LocalDateTime dt = brute.contains("T")
                        ? LocalDateTime.parse(brute)
                        : LocalDateTime.parse(brute, SQLITE_DT);
                result.add(new Paiement(
                        rs.getInt("id"),
                        rs.getInt("abonnement_id"),
                        rs.getInt("membre_id"),
                        rs.getDouble("montant"),
                        ModePaiement.valueOf(rs.getString("mode_paiement")),
                        dt,
                        rs.getString("libelle")
                ));
            }
            return result;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la lecture des paiements.", e);
        }
    }
}
