package com.gymmanager.dao;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Accès aux données JDBC pour la table utilisateurs.
 */
public class UtilisateurDao {

    private final DatabaseManager db;

    public UtilisateurDao(DatabaseManager db) {
        this.db = db;
    }

    public Optional<Utilisateur> trouverParUsername(String username) {
        String sql = "SELECT * FROM utilisateurs WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Utilisateur(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("nom_complet"),
                            rs.getString("role")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new GymException("Erreur lors de la recherche de l'utilisateur.", e);
        }
    }
}
