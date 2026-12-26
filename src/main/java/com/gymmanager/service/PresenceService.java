package com.gymmanager.service;

import com.gymmanager.dao.MembreDao;
import com.gymmanager.dao.PresenceDao;
import com.gymmanager.exception.MembreIntrouvableException;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.Presence;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Contrôle d'accès et enregistrement des passages à la salle.
 */
public class PresenceService {

    private final PresenceDao presenceDao;
    private final MembreDao membreDao;
    private final AbonnementService abonnementService;

    public PresenceService(PresenceDao presenceDao, MembreDao membreDao, AbonnementService abonnementService) {
        this.presenceDao = presenceDao;
        this.membreDao = membreDao;
        this.abonnementService = abonnementService;
    }

    public Presence enregistrerPassage(int membreId) {
        return enregistrerPassage(membreId, LocalDateTime.now());
    }

    public Presence enregistrerPassage(int membreId, LocalDateTime dateHeure) {
        if (dateHeure == null) {
            throw new com.gymmanager.exception.ValidationException("La date/heure du passage est obligatoire.");
        }
        Membre membre = membreDao.trouverParId(membreId)
                .orElseThrow(() -> new MembreIntrouvableException(membreId));

        if (!membre.estActif()) {
            Presence refuse = new Presence(membreId, dateHeure, false, "Membre inactif");
            return presenceDao.enregistrer(refuse);
        }

        LocalDate datePassage = dateHeure.toLocalDate();
        Optional<Abonnement> valide = abonnementService.trouverAbonnementValide(membreId, datePassage);
        if (valide.isEmpty()) {
            Presence refuse = new Presence(membreId, dateHeure, false, "Aucun abonnement valide");
            return presenceDao.enregistrer(refuse);
        }

        Presence autorise = new Presence(membreId, dateHeure, true,
                "Accès autorisé (" + valide.get().getLibelle() + ")");
        return presenceDao.enregistrer(autorise);
    }

    public List<Presence> listerRecentes(int limite) {
        return presenceDao.listerRecentes(limite);
    }

    public List<Presence> listerToutes() {
        return presenceDao.listerToutes();
    }
}
