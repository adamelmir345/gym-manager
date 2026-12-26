package com.gymmanager.model;

import java.time.LocalDate;

/**
 * Abonnement Standard : accès illimité plein tarif.
 */
public class AbonnementStandard extends Abonnement {

    public static final double TARIF_MENSUEL = 39.90;

    public AbonnementStandard(int membreId, LocalDate dateDebut, int dureeMois) {
        super(membreId, dateDebut, dureeMois);
    }

    public AbonnementStandard(Integer id, int membreId, LocalDate dateDebut, LocalDate dateExpiration,
                              int dureeMois, double prixTotal, StatutAbonnement statut) {
        super(id, membreId, dateDebut, dateExpiration, dureeMois, prixTotal, statut);
    }

    @Override
    public String getCodeType() {
        return TypeAbonnement.STANDARD;
    }

    @Override
    public String getLibelle() {
        return "Standard";
    }

    @Override
    public double getTarifMensuel() {
        return TARIF_MENSUEL;
    }
}
