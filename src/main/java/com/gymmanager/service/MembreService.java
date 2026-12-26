package com.gymmanager.service;

import com.gymmanager.dao.MembreDao;
import com.gymmanager.exception.MembreIntrouvableException;
import com.gymmanager.exception.ValidationException;
import com.gymmanager.model.Membre;
import com.gymmanager.model.StatutMembre;

import java.util.List;
import java.util.Optional;

/**
 * Règles métier liées à la gestion des membres.
 */
public class MembreService {

    private final MembreDao membreDao;

    public MembreService(MembreDao membreDao) {
        this.membreDao = membreDao;
    }

    public Membre ajouterMembre(String nom, String prenom, String email, String telephone) {
        String nomNet = validerChampObligatoire(nom, "Le nom");
        String prenomNet = validerChampObligatoire(prenom, "Le prénom");
        String emailNet = validerEmail(email);
        String telNet = telephone == null ? "" : telephone.trim();

        Optional<Membre> existant = membreDao.trouverParEmail(emailNet);
        if (existant.isPresent()) {
            throw new ValidationException("Un membre existe déjà avec l'email : " + emailNet);
        }

        Membre membre = new Membre(nomNet, prenomNet, emailNet, telNet);
        return membreDao.creer(membre);
    }

    public List<Membre> listerMembres() {
        return membreDao.listerTous();
    }

    public List<Membre> rechercherMembres(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return membreDao.listerTous();
        }
        return membreDao.rechercher(motCle.trim());
    }

    public Membre trouverParId(int id) {
        return membreDao.trouverParId(id)
                .orElseThrow(() -> new MembreIntrouvableException(id));
    }

    public Membre modifierMembre(int id, String nom, String prenom, String email, String telephone) {
        Membre membre = trouverParId(id);
        String nomNet = validerChampObligatoire(nom, "Le nom");
        String prenomNet = validerChampObligatoire(prenom, "Le prénom");
        String emailNet = validerEmail(email);
        String telNet = telephone == null ? "" : telephone.trim();

        Optional<Membre> autre = membreDao.trouverParEmail(emailNet);
        if (autre.isPresent() && !autre.get().getId().equals(id)) {
            throw new ValidationException("Cet email est déjà attribué à un autre membre.");
        }

        membre.setNom(nomNet);
        membre.setPrenom(prenomNet);
        membre.setEmail(emailNet);
        membre.setTelephone(telNet);
        membreDao.mettreAJour(membre);
        return membre;
    }

    public void desactiverMembre(int id) {
        trouverParId(id);
        membreDao.changerStatut(id, StatutMembre.INACTIF);
    }

    public void reactiverMembre(int id) {
        trouverParId(id);
        membreDao.changerStatut(id, StatutMembre.ACTIF);
    }

    private String validerChampObligatoire(String valeur, String libelle) {
        if (valeur == null || valeur.isBlank()) {
            throw new ValidationException(libelle + " est obligatoire.");
        }
        return valeur.trim();
    }

    private String validerEmail(String email) {
        String nettoye = validerChampObligatoire(email, "L'email").toLowerCase();
        if (!nettoye.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("Format d'email invalide : " + email);
        }
        return nettoye;
    }
}
