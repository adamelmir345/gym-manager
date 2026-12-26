package com.gymmanager.model;

import java.time.LocalDateTime;

/**
 * Représente un paiement enregistré lors d'une souscription ou d'un renouvellement.
 */
public class Paiement {

    private Integer id;
    private int abonnementId;
    private int membreId;
    private double montant;
    private ModePaiement modePaiement;
    private LocalDateTime datePaiement;
    private String libelle;

    public Paiement(Integer id, int abonnementId, int membreId, double montant,
                    ModePaiement modePaiement, LocalDateTime datePaiement, String libelle) {
        this.id = id;
        this.abonnementId = abonnementId;
        this.membreId = membreId;
        this.montant = montant;
        this.modePaiement = modePaiement;
        this.datePaiement = datePaiement;
        this.libelle = libelle;
    }

    public Paiement(int abonnementId, int membreId, double montant,
                    ModePaiement modePaiement, LocalDateTime datePaiement, String libelle) {
        this(null, abonnementId, membreId, montant, modePaiement, datePaiement, libelle);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getAbonnementId() {
        return abonnementId;
    }

    public int getMembreId() {
        return membreId;
    }

    public double getMontant() {
        return montant;
    }

    public ModePaiement getModePaiement() {
        return modePaiement;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public String getLibelle() {
        return libelle;
    }
}
