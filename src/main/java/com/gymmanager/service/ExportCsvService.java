package com.gymmanager.service;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.Paiement;
import com.gymmanager.model.Presence;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Exporte les données principales au format CSV (séparateur ';', encodage UTF-8).
 */
public class ExportCsvService {

    private static final String SEPARATEUR = ";";
    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Path exporterMembres(List<Membre> membres, Path destination) {
        assurerDossierParent(destination);
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write("id;nom;prenom;email;telephone;date_inscription;statut");
            writer.newLine();
            for (Membre m : membres) {
                writer.write(String.join(SEPARATEUR,
                        String.valueOf(m.getId()),
                        echapper(m.getNom()),
                        echapper(m.getPrenom()),
                        echapper(m.getEmail()),
                        echapper(m.getTelephone()),
                        String.valueOf(m.getDateInscription()),
                        m.getStatut().name()
                ));
                writer.newLine();
            }
            return destination;
        } catch (IOException e) {
            throw new GymException("Échec de l'export CSV des membres : " + e.getMessage(), e);
        }
    }

    public Path exporterAbonnements(List<Abonnement> abonnements, Path destination) {
        assurerDossierParent(destination);
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write("id;membre_id;type;date_debut;date_expiration;duree_mois;prix_total_eur;statut");
            writer.newLine();
            for (Abonnement a : abonnements) {
                writer.write(String.join(SEPARATEUR,
                        String.valueOf(a.getId()),
                        String.valueOf(a.getMembreId()),
                        a.getCodeType(),
                        String.valueOf(a.getDateDebut()),
                        String.valueOf(a.getDateExpiration()),
                        String.valueOf(a.getDureeMois()),
                        String.format(Locale.US, "%.2f", a.getPrixTotal()),
                        a.getStatut().name()
                ));
                writer.newLine();
            }
            return destination;
        } catch (IOException e) {
            throw new GymException("Échec de l'export CSV des abonnements : " + e.getMessage(), e);
        }
    }

    public Path exporterPresences(List<Presence> presences, Path destination) {
        assurerDossierParent(destination);
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write("id;membre_id;date_heure;acces_autorise;motif");
            writer.newLine();
            for (Presence p : presences) {
                writer.write(String.join(SEPARATEUR,
                        String.valueOf(p.getId()),
                        String.valueOf(p.getMembreId()),
                        p.getDateHeure().format(DT_FORMAT),
                        p.isAccesAutorise() ? "AUTORISE" : "REFUSE",
                        echapper(p.getMotif())
                ));
                writer.newLine();
            }
            return destination;
        } catch (IOException e) {
            throw new GymException("Échec de l'export CSV des présences : " + e.getMessage(), e);
        }
    }

    public Path exporterPaiements(List<Paiement> paiements, Path destination) {
        assurerDossierParent(destination);
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write("id;abonnement_id;membre_id;montant_eur;mode_paiement;date_paiement;libelle");
            writer.newLine();
            for (Paiement p : paiements) {
                writer.write(String.join(SEPARATEUR,
                        String.valueOf(p.getId()),
                        String.valueOf(p.getAbonnementId()),
                        String.valueOf(p.getMembreId()),
                        String.format(Locale.US, "%.2f", p.getMontant()),
                        p.getModePaiement().name(),
                        p.getDatePaiement().format(DT_FORMAT),
                        echapper(p.getLibelle())
                ));
                writer.newLine();
            }
            return destination;
        } catch (IOException e) {
            throw new GymException("Échec de l'export CSV des paiements : " + e.getMessage(), e);
        }
    }

    private void assurerDossierParent(Path destination) {
        try {
            Path parent = destination.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new GymException("Impossible de créer le dossier d'export : " + e.getMessage(), e);
        }
    }

    private String echapper(String valeur) {
        if (valeur == null) {
            return "";
        }
        String propre = valeur;
        if (!propre.isEmpty() && "=+-@".indexOf(propre.charAt(0)) >= 0) {
            propre = "'" + propre;
        }
        if (propre.contains(SEPARATEUR) || propre.contains("\"")
                || propre.contains("\n") || propre.contains("\r")) {
            return "\"" + propre.replace("\"", "\"\"") + "\"";
        }
        return propre;
    }
}
