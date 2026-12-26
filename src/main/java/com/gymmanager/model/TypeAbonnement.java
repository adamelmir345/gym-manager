package com.gymmanager.model;

/**
 * Contrat commun définissant un type d'abonnement et son calcul tarifaire.
 */
public interface TypeAbonnement {

    String STANDARD = "STANDARD";
    String ETUDIANT = "ETUDIANT";

    String getCodeType();

    String getLibelle();

    double getTarifMensuel();

    double calculerPrix(int dureeMois);
}
