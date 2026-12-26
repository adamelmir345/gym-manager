package com.gymmanager.service;

import com.gymmanager.dao.MembreDao;
import com.gymmanager.dao.PresenceDao;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.ResumeTableauDeBord;
import com.gymmanager.model.StatutAbonnement;
import com.gymmanager.model.TypeAbonnement;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcule les indicateurs clés et séries graphiques du tableau de bord.
 */
public class TableauDeBordService {

    public static final int SEUIL_EXPIRATION_JOURS = 7;

    private final MembreDao membreDao;
    private final AbonnementService abonnementService;
    private final PresenceDao presenceDao;

    public TableauDeBordService(MembreDao membreDao, AbonnementService abonnementService, PresenceDao presenceDao) {
        this.membreDao = membreDao;
        this.abonnementService = abonnementService;
        this.presenceDao = presenceDao;
    }

    public ResumeTableauDeBord genererResume() {
        LocalDate aujourdhui = LocalDate.now();
        List<Membre> membres = membreDao.listerTous();
        List<Abonnement> abonnements = abonnementService.listerTous();

        int actifs = (int) membres.stream().filter(Membre::estActif).count();
        int inactifs = membres.size() - actifs;

        int aboActifs = (int) abonnements.stream()
                .filter(a -> a.getStatut() == StatutAbonnement.ACTIF)
                .count();
        int aboExpires = (int) abonnements.stream()
                .filter(a -> a.getStatut() == StatutAbonnement.EXPIRE)
                .count();

        double revenusActifs = abonnements.stream()
                .filter(a -> a.getStatut() == StatutAbonnement.ACTIF)
                .mapToDouble(Abonnement::getPrixTotal)
                .sum();
        double revenusTotaux = abonnements.stream()
                .filter(a -> a.getStatut() != StatutAbonnement.ANNULE)
                .mapToDouble(Abonnement::getPrixTotal)
                .sum();
        double revenusStandard = abonnements.stream()
                .filter(a -> a.getStatut() != StatutAbonnement.ANNULE)
                .filter(a -> TypeAbonnement.STANDARD.equals(a.getCodeType()))
                .mapToDouble(Abonnement::getPrixTotal)
                .sum();
        double revenusEtudiant = abonnements.stream()
                .filter(a -> a.getStatut() != StatutAbonnement.ANNULE)
                .filter(a -> TypeAbonnement.ETUDIANT.equals(a.getCodeType()))
                .mapToDouble(Abonnement::getPrixTotal)
                .sum();

        List<Abonnement> expirationsProches = abonnements.stream()
                .filter(a -> a.expireBientot(aujourdhui, SEUIL_EXPIRATION_JOURS))
                .sorted(Comparator.comparing(Abonnement::getDateExpiration))
                .toList();

        Map<LocalDate, Integer> passagesParJour = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate jour = aujourdhui.minusDays(i);
            passagesParJour.put(jour, presenceDao.compterPassagesDuJour(jour));
        }

        int passagesAujourdhui = passagesParJour.getOrDefault(aujourdhui, 0);

        return new ResumeTableauDeBord(
                membres.size(),
                actifs,
                inactifs,
                aboActifs,
                aboExpires,
                passagesAujourdhui,
                arrondir(revenusActifs),
                arrondir(revenusTotaux),
                arrondir(revenusStandard),
                arrondir(revenusEtudiant),
                passagesParJour,
                expirationsProches
        );
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
