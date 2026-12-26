package com.gymmanager.service;

import com.gymmanager.dao.AbonnementDao;
import com.gymmanager.dao.DatabaseManager;
import com.gymmanager.dao.MembreDao;
import com.gymmanager.dao.PaiementDao;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.ModePaiement;
import com.gymmanager.model.TypeAbonnement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaiementServiceTest {

    @TempDir
    Path tempDir;

    private MembreService membreService;
    private AbonnementService abonnementService;
    private PaiementService paiementService;

    @BeforeEach
    void setUp() {
        DatabaseManager db = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("test-pay.db"));
        db.initialiser(false);

        MembreDao membreDao = new MembreDao(db);
        AbonnementDao abonnementDao = new AbonnementDao(db);
        PaiementDao paiementDao = new PaiementDao(db);

        membreService = new MembreService(membreDao);
        abonnementService = new AbonnementService(abonnementDao, membreDao);
        paiementService = new PaiementService(paiementDao);
    }

    @Test
    void enregistrerEtTotalEncaisse_cumuleCorrectement() {
        Membre m = membreService.ajouterMembre("Test", "Pay", "pay@test.fr", "");
        Abonnement abo = abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, LocalDate.now(), 1);

        paiementService.enregistrer(abo.getId(), m.getId(), 39.90, ModePaiement.CB, "Souscription");
        paiementService.enregistrer(abo.getId(), m.getId(), 24.90, ModePaiement.ESPECES, "Renouvellement");

        assertEquals(2, paiementService.listerTous().size());
        assertEquals(64.80, paiementService.totalEncaisse(), 0.001);
    }
}
