package com.gymmanager.service;

import com.gymmanager.dao.UtilisateurDao;
import com.gymmanager.exception.ValidationException;
import com.gymmanager.model.Utilisateur;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Service d'authentification simple avec hachage SHA-256 (bibliothèque standard Java).
 */
public class AuthService {

    private final UtilisateurDao utilisateurDao;

    public AuthService(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public Utilisateur authentifier(String username, String motDePasse) {
        if (username == null || username.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            throw new ValidationException("Veuillez renseigner l'identifiant et le mot de passe.");
        }
        String hash = sha256(motDePasse);
        Utilisateur user = utilisateurDao.trouverParUsername(username.trim())
                .orElseThrow(() -> new ValidationException("Identifiant ou mot de passe incorrect."));
        if (!user.getPasswordHash().equalsIgnoreCase(hash)) {
            throw new ValidationException("Identifiant ou mot de passe incorrect.");
        }
        return user;
    }

    public static String sha256(String texte) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(texte.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algorithme SHA-256 indisponible", e);
        }
    }
}
