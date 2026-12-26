package com.gymmanager.dao;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Presence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès aux données JDBC pour la table presences.
 */
public class PresenceDao {

    private static final DateTimeFormatter SQLITE_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DatabaseManager db;

    public PresenceDao(DatabaseManager db) {
        this.db = db;
    }

    public Presence enregistrer(Presence presence) {
        String sql = """
                INSERT INTO presences (membre_id, date_heure, acces_autorise, motif)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, presence.getMembreId());
            ps.setString(2, presence.getDateHeure().format(SQLITE_DT));
            ps.setInt(3, presence.isAccesAutorise() ? 1 : 0);
            ps.setString(4, presence.getMotif());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    presence.setId(keys.getInt(1));
                }
            }
            return presence;
        } catch (SQLException e) {
            throw new GymException("Impossible d'enregistrer le passage : " + e.getMessage(), e);
        }
    }

    public List<Presence> listerRecentes(int limite) {
        String sql = "SELECT * FROM presences ORDER BY date_heure DESC, id DESC LIMIT ?";
        List<Presence> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapper(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la lecture des présences.", e);
        }
    }

    public List<Presence> listerToutes() {
        String sql = "SELECT * FROM presences ORDER BY date_heure DESC, id DESC";
        List<Presence> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapper(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la lecture complète des présences.", e);
        }
    }

    public int compterPassagesDuJour(LocalDate date) {
        String sql = """
                SELECT COUNT(*) FROM presences
                WHERE date_heure >= ? AND date_heure < ? AND acces_autorise = 1
                """;
        String debut = date.toString() + " 00:00:00";
        String fin = date.plusDays(1).toString() + " 00:00:00";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, debut);
            ps.setString(2, fin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new GymException("Erreur lors du comptage des passages du jour.", e);
        }
    }

    private Presence mapper(ResultSet rs) throws SQLException {
        String brute = rs.getString("date_heure");
        LocalDateTime dateHeure = brute.contains("T")
                ? LocalDateTime.parse(brute)
                : LocalDateTime.parse(brute, SQLITE_DT);
        return new Presence(
                rs.getInt("id"),
                rs.getInt("membre_id"),
                dateHeure,
                rs.getInt("acces_autorise") == 1,
                rs.getString("motif")
        );
    }
}
