package com.gymmanager.service;

import com.gymmanager.dao.DatabaseManager;
import com.gymmanager.dao.MembreDao;
import com.gymmanager.exception.ValidationException;
import com.gymmanager.model.Membre;
import com.gymmanager.model.StatutMembre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MembreServiceTest {

    @TempDir
    Path tempDir;

    private MembreService membreService;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("test-membres.db");
        DatabaseManager db = new DatabaseManager("jdbc:sqlite:" + dbFile);
        db.initialiser(false);
        membreService = new MembreService(new MembreDao(db));
    }

    @Test
    void ajouterEtRechercherMembre_fonctionne() {
        membreService.ajouterMembre("Bernard", "Luc", "luc.bernard@test.fr", "0611223344");

        List<Membre> trouves = membreService.rechercherMembres("bernard");

        assertEquals(1, trouves.size());
        assertEquals("Luc", trouves.get(0).getPrenom());
    }

    @Test
    void ajouterMembre_emailEnDouble_leveValidationException() {
        membreService.ajouterMembre("A", "B", "dup@test.fr", "");

        assertThrows(ValidationException.class,
                () -> membreService.ajouterMembre("C", "D", "DUP@test.fr", ""));
    }

    @Test
    void desactiverEtReactiverMembre_changeStatut() {
        Membre m = membreService.ajouterMembre("Petit", "Emma", "emma@test.fr", "");

        membreService.desactiverMembre(m.getId());
        assertEquals(StatutMembre.INACTIF, membreService.trouverParId(m.getId()).getStatut());

        membreService.reactiverMembre(m.getId());
        assertEquals(StatutMembre.ACTIF, membreService.trouverParId(m.getId()).getStatut());
    }
}
