package com.gymmanager.service;

import com.gymmanager.dao.DatabaseManager;
import com.gymmanager.dao.UtilisateurDao;
import com.gymmanager.exception.ValidationException;
import com.gymmanager.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DatabaseManager db = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("test-auth.db"));
        db.initialiser(false);
        authService = new AuthService(new UtilisateurDao(db));
    }

    @Test
    void authentifier_adminParDefaut_reussit() {
        Utilisateur user = authService.authentifier("admin", "admin123");
        assertEquals("admin", user.getUsername());
        assertEquals("GERANT", user.getRole());
    }

    @Test
    void authentifier_mauvaisMotDePasse_leveValidationException() {
        assertThrows(ValidationException.class,
                () -> authService.authentifier("admin", "mauvais"));
    }

    @Test
    void authentifier_champsVides_leveValidationException() {
        assertThrows(ValidationException.class,
                () -> authService.authentifier("", ""));
    }
}
