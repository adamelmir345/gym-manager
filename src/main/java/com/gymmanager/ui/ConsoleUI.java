package com.gymmanager.ui;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.Presence;
import com.gymmanager.model.ResumeTableauDeBord;
import com.gymmanager.model.TypeAbonnement;
import com.gymmanager.service.AbonnementService;
import com.gymmanager.service.ExportCsvService;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.PresenceService;
import com.gymmanager.service.TableauDeBordService;

import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Interface console structurée de GymManager.
 */
public class ConsoleUI {

    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final SaisieUtil saisie;
    private final MembreService membreService;
    private final AbonnementService abonnementService;
    private final PresenceService presenceService;
    private final TableauDeBordService tableauDeBordService;
    private final ExportCsvService exportCsvService;

    public ConsoleUI(MembreService membreService,
                     AbonnementService abonnementService,
                     PresenceService presenceService,
                     TableauDeBordService tableauDeBordService,
                     ExportCsvService exportCsvService) {
        this.saisie = new SaisieUtil(new Scanner(System.in));
        this.membreService = membreService;
        this.abonnementService = abonnementService;
        this.presenceService = presenceService;
        this.tableauDeBordService = tableauDeBordService;
        this.exportCsvService = exportCsvService;
    }

    public void demarrer() {
        afficherBanniere();
        boolean continuer = true;
        while (continuer) {
            afficherMenuPrincipal();
            int choix = saisie.lireEntierEntre("Votre choix : ", 0, 5);
            try {
                switch (choix) {
                    case 1 -> menuMembres();
                    case 2 -> menuAbonnements();
                    case 3 -> menuPresences();
                    case 4 -> afficherTableauDeBord();
                    case 5 -> menuExports();
                    case 0 -> {
                        continuer = false;
                        System.out.println("\nMerci d'avoir utilisé GymManager. À bientôt !");
                    }
                    default -> { }
                }
            } catch (GymException e) {
                System.out.println("\n  [ERREUR] " + e.getMessage());
            }
        }
    }

    private void afficherBanniere() {
        System.out.println("====================================================");
        System.out.println("         GYMMANAGER - Gestion de Salle de Sport     ");
        System.out.println("====================================================");
    }

    private void afficherMenuPrincipal() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        System.out.println("1. Gestion des membres");
        System.out.println("2. Gestion des abonnements");
        System.out.println("3. Passages & contrôle d'accès");
        System.out.println("4. Tableau de bord");
        System.out.println("5. Exports CSV");
        System.out.println("0. Quitter");
    }

    // ==================== 1. MEMBRES ====================

    private void menuMembres() {
        System.out.println("\n--- GESTION DES MEMBRES ---");
        System.out.println("1. Lister tous les membres");
        System.out.println("2. Ajouter un membre");
        System.out.println("3. Rechercher un membre");
        System.out.println("4. Modifier un membre");
        System.out.println("5. Désactiver un membre (suppression logique)");
        System.out.println("6. Réactiver un membre");
        System.out.println("0. Retour");

        int choix = saisie.lireEntierEntre("Votre choix : ", 0, 6);
        switch (choix) {
            case 1 -> afficherTableMembres(membreService.listerMembres());
            case 2 -> ajouterMembre();
            case 3 -> {
                String motCle = saisie.lireTexte("Mot-clé (nom, prénom ou email) : ");
                afficherTableMembres(membreService.rechercherMembres(motCle));
            }
            case 4 -> modifierMembre();
            case 5 -> {
                int id = saisie.lireEntier("ID du membre à désactiver : ");
                membreService.desactiverMembre(id);
                System.out.println("  [OK] Membre #" + id + " passé en INACTIF.");
            }
            case 6 -> {
                int id = saisie.lireEntier("ID du membre à réactiver : ");
                membreService.reactiverMembre(id);
                System.out.println("  [OK] Membre #" + id + " réactivé.");
            }
            default -> { }
        }
    }

    private void ajouterMembre() {
        System.out.println("\n-- Nouveau membre --");
        String nom = saisie.lireTexteObligatoire("Nom : ");
        String prenom = saisie.lireTexteObligatoire("Prénom : ");
        String email = saisie.lireTexteObligatoire("Email : ");
        String telephone = saisie.lireTexte("Téléphone (optionnel) : ");
        Membre cree = membreService.ajouterMembre(nom, prenom, email, telephone);
        System.out.println("  [OK] Membre ajouté avec l'ID #" + cree.getId() + " (" + cree.getNomComplet() + ").");
    }

    private void modifierMembre() {
        int id = saisie.lireEntier("ID du membre à modifier : ");
        Membre existant = membreService.trouverParId(id);
        String nom = saisie.lireTexteAvecDefaut("Nom", existant.getNom());
        String prenom = saisie.lireTexteAvecDefaut("Prénom", existant.getPrenom());
        String email = saisie.lireTexteAvecDefaut("Email", existant.getEmail());
        String tel = saisie.lireTexteAvecDefaut("Téléphone", existant.getTelephone());
        membreService.modifierMembre(id, nom, prenom, email, tel);
        System.out.println("  [OK] Membre #" + id + " mis à jour.");
    }

    private void afficherTableMembres(List<Membre> membres) {
        if (membres.isEmpty()) {
            System.out.println("  Aucun membre trouvé.");
            return;
        }
        System.out.println("\n+-----+-----------------+-----------------+---------------------------+--------------+------------+");
        System.out.printf("| %-3s | %-15s | %-15s | %-25s | %-12s | %-10s |%n",
                "ID", "Nom", "Prénom", "Email", "Téléphone", "Statut");
        System.out.println("+-----+-----------------+-----------------+---------------------------+--------------+------------+");
        for (Membre m : membres) {
            System.out.printf("| %-3d | %-15s | %-15s | %-25s | %-12s | %-10s |%n",
                    m.getId(),
                    tronquer(m.getNom(), 15),
                    tronquer(m.getPrenom(), 15),
                    tronquer(m.getEmail(), 25),
                    tronquer(m.getTelephone(), 12),
                    m.getStatut());
        }
        System.out.println("+-----+-----------------+-----------------+---------------------------+--------------+------------+");
    }

    // ==================== 2. ABONNEMENTS ====================

    private void menuAbonnements() {
        System.out.println("\n--- GESTION DES ABONNEMENTS ---");
        System.out.println("1. Lister tous les abonnements");
        System.out.println("2. Voir les abonnements d'un membre");
        System.out.println("3. Souscrire un nouvel abonnement");
        System.out.println("4. Renouveler un abonnement");
        System.out.println("5. Annuler un abonnement");
        System.out.println("0. Retour");

        int choix = saisie.lireEntierEntre("Votre choix : ", 0, 5);
        switch (choix) {
            case 1 -> afficherTableAbonnements(abonnementService.listerTous());
            case 2 -> {
                int membreId = saisie.lireEntier("ID du membre : ");
                afficherTableAbonnements(abonnementService.listerParMembre(membreId));
            }
            case 3 -> souscrireAbonnement();
            case 4 -> renouvelerAbonnement();
            case 5 -> {
                int aboId = saisie.lireEntier("ID de l'abonnement à annuler : ");
                abonnementService.annuler(aboId);
                System.out.println("  [OK] Abonnement #" + aboId + " annulé.");
            }
            default -> { }
        }
    }

    private void souscrireAbonnement() {
        int membreId = saisie.lireEntier("ID du membre : ");
        System.out.println("Type : 1. Standard (39.90 EUR/mois)   2. Étudiant (24.90 EUR/mois)");
        int typeChoix = saisie.lireEntierEntre("Choix du type : ", 1, 2);
        String codeType = (typeChoix == 1) ? TypeAbonnement.STANDARD : TypeAbonnement.ETUDIANT;
        int duree = saisie.lireEntierEntre("Durée en mois (1 à 24) : ", 1, 24);

        Abonnement cree = abonnementService.souscrire(membreId, codeType, duree);
        System.out.printf("  [OK] Abonnement #%d créé (%s, %d mois) -> Total : %.2f EUR | Expire le %s%n",
                cree.getId(), cree.getLibelle(), cree.getDureeMois(), cree.getPrixTotal(), cree.getDateExpiration());
    }

    private void renouvelerAbonnement() {
        int aboId = saisie.lireEntier("ID de l'abonnement à renouveler : ");
        int duree = saisie.lireEntierEntre("Mois supplémentaires (1 à 24) : ", 1, 24);
        Abonnement maj = abonnementService.renouveler(aboId, duree);
        System.out.printf("  [OK] Abonnement #%d renouvelé -> Nouvelle expiration : %s | Total cumulé : %.2f EUR%n",
                maj.getId(), maj.getDateExpiration(), maj.getPrixTotal());
    }

    private void afficherTableAbonnements(List<Abonnement> abonnements) {
        if (abonnements.isEmpty()) {
            System.out.println("  Aucun abonnement trouvé.");
            return;
        }
        System.out.println("\n+-----+--------+----------+------------+------------+-------+-----------+--------+");
        System.out.printf("| %-3s | %-6s | %-8s | %-10s | %-10s | %-5s | %-9s | %-6s |%n",
                "ID", "Membre", "Type", "Début", "Expiration", "Mois", "Total EUR", "Statut");
        System.out.println("+-----+--------+----------+------------+------------+-------+-----------+--------+");
        for (Abonnement a : abonnements) {
            System.out.printf("| %-3d | #%-5d | %-8s | %-10s | %-10s | %-5d | %9.2f | %-6s |%n",
                    a.getId(),
                    a.getMembreId(),
                    tronquer(a.getLibelle(), 8),
                    a.getDateDebut(),
                    a.getDateExpiration(),
                    a.getDureeMois(),
                    a.getPrixTotal(),
                    a.getStatut());
        }
        System.out.println("+-----+--------+----------+------------+------------+-------+-----------+--------+");
    }

    // ==================== 3. PRESENCES ====================

    private void menuPresences() {
        System.out.println("\n--- PASSAGES & CONTRÔLE D'ACCÈS ---");
        System.out.println("1. Enregistrer un passage (vérification automatique)");
        System.out.println("2. Afficher les 15 derniers passages");
        System.out.println("0. Retour");

        int choix = saisie.lireEntierEntre("Votre choix : ", 0, 2);
        switch (choix) {
            case 1 -> {
                int membreId = saisie.lireEntier("ID du membre : ");
                Presence p = presenceService.enregistrerPassage(membreId);
                String etat = p.isAccesAutorise() ? "AUTORISÉ" : "REFUSÉ";
                System.out.printf("  [%s] Membre #%d -> %s (%s)%n",
                        etat, p.getMembreId(), p.getMotif(), p.getDateHeure().format(DT_FORMAT));
            }
            case 2 -> afficherTablePresences(presenceService.listerRecentes(15));
            default -> { }
        }
    }

    private void afficherTablePresences(List<Presence> presences) {
        if (presences.isEmpty()) {
            System.out.println("  Aucun passage enregistré.");
            return;
        }
        System.out.println("\n+-----+--------+------------------+----------+--------------------------------+");
        System.out.printf("| %-3s | %-6s | %-16s | %-8s | %-30s |%n",
                "ID", "Membre", "Date/Heure", "Accès", "Motif");
        System.out.println("+-----+--------+------------------+----------+--------------------------------+");
        for (Presence p : presences) {
            System.out.printf("| %-3d | #%-5d | %-16s | %-8s | %-30s |%n",
                    p.getId(),
                    p.getMembreId(),
                    p.getDateHeure().format(DT_FORMAT),
                    p.isAccesAutorise() ? "AUTORISE" : "REFUSE",
                    tronquer(p.getMotif(), 30));
        }
        System.out.println("+-----+--------+------------------+----------+--------------------------------+");
    }

    // ==================== 4. TABLEAU DE BORD ====================

    private void afficherTableauDeBord() {
        ResumeTableauDeBord r = tableauDeBordService.genererResume();
        System.out.println("\n================ TABLEAU DE BORD ================");
        System.out.printf("Membres total       : %d (actifs: %d | inactifs: %d)%n",
                r.getTotalMembres(), r.getMembresActifs(), r.getMembresInactifs());
        System.out.printf("Abonnements         : %d actifs | %d expirés%n",
                r.getAbonnementsActifs(), r.getAbonnementsExpires());
        System.out.printf("Passages du jour    : %d accès autorisé(s)%n", r.getPassagesAujourdhui());
        System.out.printf("Revenus actifs      : %.2f EUR%n", r.getRevenusActifs());
        System.out.printf("Revenus cumulés     : %.2f EUR%n", r.getRevenusTotaux());
        System.out.println("-------------------------------------------------");
        System.out.printf("Expirations proches (<= %d jours) :%n", TableauDeBordService.SEUIL_EXPIRATION_JOURS);
        if (r.getExpirationsProches().isEmpty()) {
            System.out.println("  Aucune expiration imminente.");
        } else {
            for (Abonnement a : r.getExpirationsProches()) {
                System.out.printf("  - Abonnement #%d (membre #%d, %s) expire le %s%n",
                        a.getId(), a.getMembreId(), a.getLibelle(), a.getDateExpiration());
            }
        }
        System.out.println("=================================================");
    }

    // ==================== 5. EXPORTS CSV ====================

    private void menuExports() {
        System.out.println("\n--- EXPORTS CSV ---");
        System.out.println("1. Exporter la liste des membres (exports/membres.csv)");
        System.out.println("2. Exporter la liste des abonnements (exports/abonnements.csv)");
        System.out.println("0. Retour");

        int choix = saisie.lireEntierEntre("Votre choix : ", 0, 2);
        switch (choix) {
            case 1 -> {
                Path chemin = exportCsvService.exporterMembres(
                        membreService.listerMembres(), Path.of("exports/membres.csv"));
                System.out.println("  [OK] Export créé : " + chemin.toAbsolutePath());
            }
            case 2 -> {
                Path chemin = exportCsvService.exporterAbonnements(
                        abonnementService.listerTous(), Path.of("exports/abonnements.csv"));
                System.out.println("  [OK] Export créé : " + chemin.toAbsolutePath());
            }
            default -> { }
        }
    }

    private String tronquer(String texte, int max) {
        if (texte == null) {
            return "";
        }
        return texte.length() <= max ? texte : texte.substring(0, max - 1) + "…";
    }
}
