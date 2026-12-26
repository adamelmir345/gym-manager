package com.gymmanager.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Données agrégées affichées sur le tableau de bord.
 */
public class ResumeTableauDeBord {

    private final int totalMembres;
    private final int membresActifs;
    private final int membresInactifs;
    private final int abonnementsActifs;
    private final int abonnementsExpires;
    private final int passagesAujourdhui;
    private final double revenusActifs;
    private final double revenusTotaux;
    private final double revenusStandard;
    private final double revenusEtudiant;
    private final Map<LocalDate, Integer> passagesParJour;
    private final List<Abonnement> expirationsProches;

    public ResumeTableauDeBord(int totalMembres, int membresActifs, int membresInactifs,
                               int abonnementsActifs, int abonnementsExpires, int passagesAujourdhui,
                               double revenusActifs, double revenusTotaux,
                               double revenusStandard, double revenusEtudiant,
                               Map<LocalDate, Integer> passagesParJour,
                               List<Abonnement> expirationsProches) {
        this.totalMembres = totalMembres;
        this.membresActifs = membresActifs;
        this.membresInactifs = membresInactifs;
        this.abonnementsActifs = abonnementsActifs;
        this.abonnementsExpires = abonnementsExpires;
        this.passagesAujourdhui = passagesAujourdhui;
        this.revenusActifs = revenusActifs;
        this.revenusTotaux = revenusTotaux;
        this.revenusStandard = revenusStandard;
        this.revenusEtudiant = revenusEtudiant;
        this.passagesParJour = passagesParJour;
        this.expirationsProches = expirationsProches;
    }

    public int getTotalMembres() {
        return totalMembres;
    }

    public int getMembresActifs() {
        return membresActifs;
    }

    public int getMembresInactifs() {
        return membresInactifs;
    }

    public int getAbonnementsActifs() {
        return abonnementsActifs;
    }

    public int getAbonnementsExpires() {
        return abonnementsExpires;
    }

    public int getPassagesAujourdhui() {
        return passagesAujourdhui;
    }

    public double getRevenusActifs() {
        return revenusActifs;
    }

    public double getRevenusTotaux() {
        return revenusTotaux;
    }

    public double getRevenusStandard() {
        return revenusStandard;
    }

    public double getRevenusEtudiant() {
        return revenusEtudiant;
    }

    public Map<LocalDate, Integer> getPassagesParJour() {
        return passagesParJour;
    }

    public List<Abonnement> getExpirationsProches() {
        return expirationsProches;
    }
}
