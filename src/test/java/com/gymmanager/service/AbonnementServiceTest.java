package com.gymmanager.service;

import com.gymmanager.dao.AbonnementDao;
import com.gymmanager.dao.DatabaseManager;
import com.gymmanager.dao.MembreDao;
import com.gymmanager.exception.AbonnementInvalideException;
import com.gymmanager.exception.ValidationException;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.StatutAbonnement;
import com.gymmanager.model.TypeAbonnement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbonnementServiceTest {

    @TempDir
    Path tempDir;

    private MembreService membreService;
    private AbonnementService abonnementService;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("test-gym.db");
        DatabaseManager db = new DatabaseManager("jdbc:sqlite:" + dbFile);
        db.initialiser(false);

        MembreDao membreDao = new MembreDao(db);
        AbonnementDao abonnementDao = new AbonnementDao(db);
        membreService = new MembreService(membreDao);
        abonnementService = new AbonnementService(abonnementDao, membreDao);
    }

    @Test
    void souscrireStandard_calculePrixEtExpiration() {
        Membre m = membreService.ajouterMembre("Dupont", "Jean", "jean.dupont@test.fr", "0600000001");
        LocalDate debut = LocalDate.of(2026, 1, 15);

        Abonnement abo = abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, debut, 3);

        assertEquals(TypeAbonnement.STANDARD, abo.getCodeType());
        assertEquals(LocalDate.of(2026, 4, 15), abo.getDateExpiration());
        assertEquals(119.70, abo.getPrixTotal(), 0.001);
        assertEquals(StatutAbonnement.ACTIF, abo.getStatut());
    }

    @Test
    void souscrireEtudiant_appliqueTarifReduit() {
        Membre m = membreService.ajouterMembre("Benali", "Sara", "sara@etu.fr", "0600000002");
        LocalDate debut = LocalDate.of(2026, 2, 1);

        Abonnement abo = abonnementService.souscrire(m.getId(), TypeAbonnement.ETUDIANT, debut, 6);

        assertEquals(TypeAbonnement.ETUDIANT, abo.getCodeType());
        assertEquals(149.40, abo.getPrixTotal(), 0.001);
        assertEquals(LocalDate.of(2026, 8, 1), abo.getDateExpiration());
    }

    @Test
    void renouveler_abonnementActif_prolongeDepuisDateExpiration() {
        Membre m = membreService.ajouterMembre("Martin", "Lea", "lea@test.fr", "");
        LocalDate debut = LocalDate.of(2026, 1, 1);
        Abonnement abo = abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, debut, 1);

        Abonnement renouvele = abonnementService.renouveler(abo.getId(), 2, LocalDate.of(2026, 1, 20));

        assertEquals(LocalDate.of(2026, 4, 1), renouvele.getDateExpiration());
        assertEquals(3, renouvele.getDureeMois());
        assertEquals(119.70, renouvele.getPrixTotal(), 0.001);
    }

    @Test
    void renouveler_abonnementExpire_repartDeLaDateDuJour() {
        Membre m = membreService.ajouterMembre("Diallo", "Omar", "omar@etu.fr", "");
        LocalDate debut = LocalDate.of(2025, 1, 1);
        Abonnement abo = abonnementService.souscrire(m.getId(), TypeAbonnement.ETUDIANT, debut, 1);
        LocalDate aujourdhui = LocalDate.of(2026, 5, 10);

        Abonnement renouvele = abonnementService.renouveler(abo.getId(), 1, aujourdhui);

        assertEquals(LocalDate.of(2026, 6, 10), renouvele.getDateExpiration());
        assertEquals(StatutAbonnement.ACTIF, renouvele.getStatut());
    }

    @Test
    void souscrire_membreInactif_leveException() {
        Membre m = membreService.ajouterMembre("Test", "Inactif", "inactif@test.fr", "");
        membreService.desactiverMembre(m.getId());

        assertThrows(AbonnementInvalideException.class,
                () -> abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, 1));
    }

    @Test
    void souscrire_dureeInvalide_leveValidationException() {
        Membre m = membreService.ajouterMembre("Test", "Duree", "duree@test.fr", "");

        assertThrows(ValidationException.class,
                () -> abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, 0));
    }

    @Test
    void trouverAbonnementValide_retourneOptionPresent() {
        Membre m = membreService.ajouterMembre("Valide", "User", "valide@test.fr", "");
        LocalDate aujourdhui = LocalDate.now();
        abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, aujourdhui, 1);

        assertTrue(abonnementService.trouverAbonnementValide(m.getId(), aujourdhui).isPresent());
    }

    @Test
    void souscrire_doubleAbonnementActif_leveException() {
        Membre m = membreService.ajouterMembre("Double", "Abo", "double@test.fr", "");
        LocalDate debut = LocalDate.now();
        abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, debut, 3);

        assertThrows(AbonnementInvalideException.class,
                () -> abonnementService.souscrire(m.getId(), TypeAbonnement.ETUDIANT, debut.plusDays(10), 1));
    }

    @Test
    void renouveler_membreInactif_leveException() {
        Membre m = membreService.ajouterMembre("Inactif", "Renew", "inactif.renew@test.fr", "");
        Abonnement abo = abonnementService.souscrire(m.getId(), TypeAbonnement.STANDARD, LocalDate.now(), 1);
        membreService.desactiverMembre(m.getId());

        assertThrows(AbonnementInvalideException.class,
                () -> abonnementService.renouveler(abo.getId(), 1));
    }
}
