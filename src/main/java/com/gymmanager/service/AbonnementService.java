package com.gymmanager.service;

import com.gymmanager.dao.AbonnementDao;
import com.gymmanager.dao.MembreDao;
import com.gymmanager.exception.AbonnementInvalideException;
import com.gymmanager.exception.MembreIntrouvableException;
import com.gymmanager.exception.ValidationException;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.StatutAbonnement;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Règles métier liées aux abonnements : souscription, calcul d'expiration,
 * renouvellement et rafraîchissement des statuts.
 */
public class AbonnementService {

    private final AbonnementDao abonnementDao;
    private final MembreDao membreDao;

    public AbonnementService(AbonnementDao abonnementDao, MembreDao membreDao) {
        this.abonnementDao = abonnementDao;
        this.membreDao = membreDao;
    }

    public Abonnement souscrire(int membreId, String codeType, int dureeMois) {
        return souscrire(membreId, codeType, LocalDate.now(), dureeMois);
    }

    public Abonnement souscrire(int membreId, String codeType, LocalDate dateDebut, int dureeMois) {
        Membre membre = membreDao.trouverParId(membreId)
                .orElseThrow(() -> new MembreIntrouvableException(membreId));
        if (!membre.estActif()) {
            throw new AbonnementInvalideException("Impossible d'abonner un membre inactif. Réactivez-le d'abord.");
        }
        if (dureeMois <= 0) {
            throw new ValidationException("La durée doit être supérieure à 0 mois.");
        }

        // Règle anti-doublon : empêche deux abonnements actifs qui se chevauchent
        rafraichirStatutsExpires();
        LocalDate dateFin = dateDebut.plusMonths(dureeMois);
        boolean chevauche = abonnementDao.listerParMembre(membreId).stream()
                .filter(a -> a.getStatut() == StatutAbonnement.ACTIF)
                .anyMatch(a -> !dateFin.isBefore(a.getDateDebut()) && !dateDebut.isAfter(a.getDateExpiration()));
        if (chevauche) {
            throw new AbonnementInvalideException(
                    "Ce membre possède déjà un abonnement actif sur cette période. Utilisez « Renouveler ».");
        }

        Abonnement abonnement = Abonnement.creer(codeType, membreId, dateDebut, dureeMois);
        return abonnementDao.creer(abonnement);
    }

    /**
     * Renouvelle un abonnement existant :
     * - s'il est encore valide aujourd'hui, la prolongation part de sa date d'expiration ;
     * - sinon, la prolongation repart à partir d'aujourd'hui.
     */
    public Abonnement renouveler(int abonnementId, int dureeMoisSupplementaires) {
        return renouveler(abonnementId, dureeMoisSupplementaires, LocalDate.now());
    }

    public Abonnement renouveler(int abonnementId, int dureeMoisSupplementaires, LocalDate aujourdhui) {
        if (dureeMoisSupplementaires <= 0) {
            throw new ValidationException("La durée de renouvellement doit être supérieure à 0 mois.");
        }
        Abonnement existant = abonnementDao.trouverParId(abonnementId)
                .orElseThrow(() -> new AbonnementInvalideException("Abonnement introuvable : #" + abonnementId));

        if (existant.getStatut() == StatutAbonnement.ANNULE) {
            throw new AbonnementInvalideException("Un abonnement annulé ne peut pas être renouvelé.");
        }

        Membre membre = membreDao.trouverParId(existant.getMembreId())
                .orElseThrow(() -> new MembreIntrouvableException(existant.getMembreId()));
        if (!membre.estActif()) {
            throw new AbonnementInvalideException(
                    "Impossible de renouveler l'abonnement d'un membre inactif. Réactivez-le d'abord.");
        }

        LocalDate baseDate = existant.getDateExpiration().isAfter(aujourdhui)
                ? existant.getDateExpiration()
                : aujourdhui;
        LocalDate nouvelleExpiration = baseDate.plusMonths(dureeMoisSupplementaires);

        // Si on réactive un abonnement expiré, vérifier qu'il ne chevauche pas un autre abonnement actif
        if (existant.getStatut() == StatutAbonnement.EXPIRE) {
            boolean chevauche = abonnementDao.listerParMembre(existant.getMembreId()).stream()
                    .filter(a -> !a.getId().equals(existant.getId()))
                    .filter(a -> a.getStatut() == StatutAbonnement.ACTIF)
                    .anyMatch(a -> !nouvelleExpiration.isBefore(a.getDateDebut())
                            && !aujourdhui.isAfter(a.getDateExpiration()));
            if (chevauche) {
                throw new AbonnementInvalideException(
                        "Ce membre possède déjà un autre abonnement actif sur cette période.");
            }
        }

        existant.setDateExpiration(nouvelleExpiration);
        existant.setDureeMois(existant.getDureeMois() + dureeMoisSupplementaires);
        double supplement = existant.calculerPrix(dureeMoisSupplementaires);
        existant.setPrixTotal(Math.round((existant.getPrixTotal() + supplement) * 100.0) / 100.0);
        existant.setStatut(StatutAbonnement.ACTIF);

        abonnementDao.mettreAJour(existant);
        return existant;
    }

    public void annuler(int abonnementId) {
        Abonnement existant = abonnementDao.trouverParId(abonnementId)
                .orElseThrow(() -> new AbonnementInvalideException("Abonnement introuvable : #" + abonnementId));
        existant.setStatut(StatutAbonnement.ANNULE);
        abonnementDao.mettreAJour(existant);
    }

    public void rafraichirStatutsExpires() {
        abonnementDao.marquerExpiresAvant(LocalDate.now());
    }

    public Optional<Abonnement> trouverAbonnementValide(int membreId, LocalDate date) {
        rafraichirStatutsExpires();
        return abonnementDao.listerParMembre(membreId).stream()
                .filter(a -> a.estValideLe(date))
                .findFirst();
    }

    public List<Abonnement> listerTous() {
        rafraichirStatutsExpires();
        return abonnementDao.listerTous();
    }

    public List<Abonnement> listerParMembre(int membreId) {
        rafraichirStatutsExpires();
        return abonnementDao.listerParMembre(membreId);
    }
}
