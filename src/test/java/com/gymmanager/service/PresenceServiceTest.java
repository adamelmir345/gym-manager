package com.gymmanager.service;

import com.gymmanager.dao.AbonnementDao;
import com.gymmanager.dao.DatabaseManager;
import com.gymmanager.dao.MembreDao;
import com.gymmanager.dao.PresenceDao;
import com.gymmanager.model.Membre;
import com.gymmanager.model.Presence;
import com.gymmanager.model.TypeAbonnement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PresenceServiceTest {

    @TempDir
    Path tempDir;

    private MembreService membreService;
    private AbonnementService abonnementService;
    private PresenceService presenceService;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("test-presences.db");
        DatabaseManager db = new DatabaseManager("jdbc:sqlite:" + dbFile);
        db.initialiser(false);

        MembreDao membreDao = new MembreDao(db);
        AbonnementDao abonnementDao = new AbonnementDao(db);
        PresenceDao presenceDao = new PresenceDao(db);

        membreService = new MembreService(membreDao);
        abonnementService = new AbonnementService(abonnementDao, membreDao);
        presenceService = new PresenceService(presenceDao, membreDao, abonnementService);
    }

    @Test
    void enregistrerPassage_avecAbonnementValide_autorise() {
        Membre m = membreService.ajouterMembre("Claire", "Dupont", "claire@test.fr", "");
        abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, LocalDate.now(), 1);

        Presence p = presenceService.enregistrerPassage(m.getId(), LocalDateTime.now());

        assertTrue(p.isAccesAutorise());
    }

    @Test
    void enregistrerPassage_sansAbonnement_refuse() {
        Membre m = membreService.ajouterMembre("Paul", "Durand", "paul@test.fr", "");

        Presence p = presenceService.enregistrerPassage(m.getId(), LocalDateTime.now());

        assertFalse(p.isAccesAutorise());
        assertEquals("Aucun abonnement valide", p.getMotif());
    }

    @Test
    void enregistrerPassage_membreInactif_refuse() {
        Membre m = membreService.ajouterMembre("Sophie", "Lefevre", "sophie@test.fr", "");
        abonnementService.souscrire(m.getId(), TypeAbonnement.ETUDIANT, LocalDate.now(), 1);
        membreService.desactiverMembre(m.getId());

        Presence p = presenceService.enregistrerPassage(m.getId(), LocalDateTime.now());

        assertFalse(p.isAccesAutorise());
        assertEquals("Membre inactif", p.getMotif());
    }
}
