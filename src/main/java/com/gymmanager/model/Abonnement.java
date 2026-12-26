package com.gymmanager.model;

import com.gymmanager.exception.ValidationException;

import java.time.LocalDate;

/**
 * Classe abstraite représentant un abonnement souscrit par un membre.
 * Les sous-classes concrétisent les règles tarifaires (Standard, Etudiant).
 */
public abstract class Abonnement implements TypeAbonnement {

    private Integer id;
    private int membreId;
    private LocalDate dateDebut;
    private LocalDate dateExpiration;
    private int dureeMois;
    private double prixTotal;
    private StatutAbonnement statut;

    protected Abonnement(Integer id, int membreId, LocalDate dateDebut, LocalDate dateExpiration,
                         int dureeMois, double prixTotal, StatutAbonnement statut) {
        this.id = id;
        this.membreId = membreId;
        this.dateDebut = dateDebut;
        this.dateExpiration = dateExpiration;
        this.dureeMois = dureeMois;
        this.prixTotal = prixTotal;
        this.statut = statut;
    }

    protected Abonnement(int membreId, LocalDate dateDebut, int dureeMois) {
        if (dureeMois <= 0) {
            throw new ValidationException("La durée de l'abonnement doit être supérieure à 0 mois.");
        }
        if (dateDebut == null) {
            throw new ValidationException("La date de début est obligatoire.");
        }
        this.membreId = membreId;
        this.dateDebut = dateDebut;
        this.dureeMois = dureeMois;
        this.dateExpiration = dateDebut.plusMonths(dureeMois);
        this.prixTotal = calculerPrix(dureeMois);
        this.statut = StatutAbonnement.ACTIF;
    }

    /**
     * Fabrique statique simple pour instancier le bon sous-type à partir du code SQL.
     */
    public static Abonnement creer(String codeType, int membreId, LocalDate dateDebut, int dureeMois) {
        if (TypeAbonnement.ETUDIANT.equalsIgnoreCase(codeType)) {
            return new AbonnementEtudiant(membreId, dateDebut, dureeMois);
        }
        if (TypeAbonnement.STANDARD.equalsIgnoreCase(codeType)) {
            return new AbonnementStandard(membreId, dateDebut, dureeMois);
        }
        throw new ValidationException("Type d'abonnement inconnu : " + codeType);
    }

    public static Abonnement reconstruire(Integer id, int membreId, String codeType,
                                          LocalDate dateDebut, LocalDate dateExpiration,
                                          int dureeMois, double prixTotal, StatutAbonnement statut) {
        if (TypeAbonnement.ETUDIANT.equalsIgnoreCase(codeType)) {
            return new AbonnementEtudiant(id, membreId, dateDebut, dateExpiration, dureeMois, prixTotal, statut);
        }
        if (TypeAbonnement.STANDARD.equalsIgnoreCase(codeType)) {
            return new AbonnementStandard(id, membreId, dateDebut, dateExpiration, dureeMois, prixTotal, statut);
        }
        throw new ValidationException("Type d'abonnement inconnu en base : " + codeType);
    }

    /**
     * Vérifie si l'abonnement est valide à une date donnée.
     */
    public boolean estValideLe(LocalDate date) {
        return statut == StatutAbonnement.ACTIF
                && !date.isBefore(dateDebut)
                && !date.isAfter(dateExpiration);
    }

    /**
     * Indique si l'abonnement expire dans les prochains jours (inclus).
     */
    public boolean expireBientot(LocalDate aujourdhui, int seuilJours) {
        if (statut != StatutAbonnement.ACTIF) {
            return false;
        }
        LocalDate limite = aujourdhui.plusDays(seuilJours);
        return !dateExpiration.isBefore(aujourdhui) && !dateExpiration.isAfter(limite);
    }

    @Override
    public double calculerPrix(int dureeMois) {
        double total = getTarifMensuel() * dureeMois;
        return Math.round(total * 100.0) / 100.0;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getMembreId() {
        return membreId;
    }

    public void setMembreId(int membreId) {
        this.membreId = membreId;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(LocalDate dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public int getDureeMois() {
        return dureeMois;
    }

    public void setDureeMois(int dureeMois) {
        this.dureeMois = dureeMois;
    }

    public double getPrixTotal() {
        return prixTotal;
    }

    public void setPrixTotal(double prixTotal) {
        this.prixTotal = prixTotal;
    }

    public StatutAbonnement getStatut() {
        return statut;
    }

    public void setStatut(StatutAbonnement statut) {
        this.statut = statut;
    }

    @Override
    public String toString() {
        return String.format("#%d [membre=%d] %s %d mois (expire %s) - %.2f EUR [%s]",
                id, membreId, getLibelle(), dureeMois, dateExpiration, prixTotal, statut);
    }
}
