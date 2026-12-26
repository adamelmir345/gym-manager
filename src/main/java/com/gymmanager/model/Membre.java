package com.gymmanager.model;

import java.time.LocalDate;

/**
 * Représente un membre inscrit à la salle de sport.
 */
public class Membre {

    private Integer id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private LocalDate dateInscription;
    private StatutMembre statut;

    public Membre() {
        this.dateInscription = LocalDate.now();
        this.statut = StatutMembre.ACTIF;
    }

    public Membre(Integer id, String nom, String prenom, String email,
                  String telephone, LocalDate dateInscription, StatutMembre statut) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.dateInscription = dateInscription;
        this.statut = statut;
    }

    public Membre(String nom, String prenom, String email, String telephone) {
        this(null, nom, prenom, email, telephone, LocalDate.now(), StatutMembre.ACTIF);
    }

    public boolean estActif() {
        return this.statut == StatutMembre.ACTIF;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public StatutMembre getStatut() {
        return statut;
    }

    public void setStatut(StatutMembre statut) {
        this.statut = statut;
    }

    @Override
    public String toString() {
        return String.format("#%d %s %s (%s) [%s]", id, prenom, nom, email, statut);
    }
}
