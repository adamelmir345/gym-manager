package com.gymmanager.model;

import java.time.LocalDateTime;

/**
 * Enregistrement d'un passage / contrôle d'accès à l'entrée de la salle.
 */
public class Presence {

    private Integer id;
    private int membreId;
    private LocalDateTime dateHeure;
    private boolean accesAutorise;
    private String motif;

    public Presence(Integer id, int membreId, LocalDateTime dateHeure, boolean accesAutorise, String motif) {
        this.id = id;
        this.membreId = membreId;
        this.dateHeure = dateHeure;
        this.accesAutorise = accesAutorise;
        this.motif = motif;
    }

    public Presence(int membreId, LocalDateTime dateHeure, boolean accesAutorise, String motif) {
        this(null, membreId, dateHeure, accesAutorise, motif);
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

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public boolean isAccesAutorise() {
        return accesAutorise;
    }

    public void setAccesAutorise(boolean accesAutorise) {
        this.accesAutorise = accesAutorise;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
