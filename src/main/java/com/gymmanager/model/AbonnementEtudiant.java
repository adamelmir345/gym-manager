package com.gymmanager.model;

import java.time.LocalDate;

/**
 * Abonnement Etudiant : accès illimité à tarif réduit.
 */
public class AbonnementEtudiant extends Abonnement {

    public static final double TARIF_MENSUEL = 24.90;

    public AbonnementEtudiant(int membreId, LocalDate dateDebut, int dureeMois) {
        super(membreId, dateDebut, dureeMois);
    }

    public AbonnementEtudiant(Integer id, int membreId, LocalDate dateDebut, LocalDate dateExpiration,
                              int dureeMois, double prixTotal, StatutAbonnement statut) {
        super(id, membreId, dateDebut, dateExpiration, dureeMois, prixTotal, statut);
    }

    @Override
    public String getCodeType() {
        return TypeAbonnement.ETUDIANT;
    }

    @Override
    public String getLibelle() {
        return "Étudiant";
    }

    @Override
    public double getTarifMensuel() {
        return TARIF_MENSUEL;
    }
}
