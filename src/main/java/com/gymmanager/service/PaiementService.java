package com.gymmanager.service;

import com.gymmanager.dao.PaiementDao;
import com.gymmanager.model.ModePaiement;
import com.gymmanager.model.Paiement;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Gestion et historique des paiements enregistrés.
 */
public class PaiementService {

    private final PaiementDao paiementDao;

    public PaiementService(PaiementDao paiementDao) {
        this.paiementDao = paiementDao;
    }

    public Paiement enregistrer(int abonnementId, int membreId, double montant,
                                ModePaiement modePaiement, String libelle) {
        ModePaiement mode = modePaiement == null ? ModePaiement.CB : modePaiement;
        Paiement paiement = new Paiement(abonnementId, membreId, montant, mode, LocalDateTime.now(), libelle);
        return paiementDao.enregistrer(paiement);
    }

    public List<Paiement> listerTous() {
        return paiementDao.listerTous();
    }

    public double totalEncaisse() {
        double sum = paiementDao.listerTous().stream()
                .mapToDouble(Paiement::getMontant)
                .sum();
        return Math.round(sum * 100.0) / 100.0;
    }
}
