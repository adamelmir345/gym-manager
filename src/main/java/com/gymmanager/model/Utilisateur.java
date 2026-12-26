package com.gymmanager.model;

/**
 * Compte utilisateur autorisé à accéder à GymManager.
 */
public class Utilisateur {

    private Integer id;
    private String username;
    private String passwordHash;
    private String nomComplet;
    private String role;

    public Utilisateur(Integer id, String username, String passwordHash, String nomComplet, String role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nomComplet = nomComplet;
        this.role = role;
    }

    public Integer getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public String getRole() {
        return role;
    }
}
