package com.gymmanager.ui.swing;

import com.gymmanager.exception.GymException;
import com.gymmanager.service.AbonnementService;
import com.gymmanager.service.ExportCsvService;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.PaiementService;
import com.gymmanager.service.PresenceService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.GridLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Vue dédiée aux exports CSV (membres, abonnements, paiements, présences).
 */
public class ExportPanel extends JPanel {

    private final MembreService membreService;
    private final AbonnementService abonnementService;
    private final PaiementService paiementService;
    private final PresenceService presenceService;
    private final ExportCsvService exportCsvService;
    private final Consumer<String> onMessage;

    public ExportPanel(MembreService membreService,
                       AbonnementService abonnementService,
                       PaiementService paiementService,
                       PresenceService presenceService,
                       ExportCsvService exportCsvService,
                       Consumer<String> onMessage) {
        this.membreService = membreService;
        this.abonnementService = abonnementService;
        this.paiementService = paiementService;
        this.presenceService = presenceService;
        this.exportCsvService = exportCsvService;
        this.onMessage = onMessage;

        setLayout(new BorderLayout(0, 18));
        setBackground(UiTheme.CONTENT_BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiTheme.creerEntetePage("Exports CSV"), BorderLayout.WEST);
        JButton btnOuvrir = UiTheme.boutonSecondaire("Ouvrir le dossier exports/");
        btnOuvrir.addActionListener(e -> ouvrirDossierExports());
        top.add(btnOuvrir, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel grille = new JPanel(new GridLayout(2, 2, 16, 16));
        grille.setOpaque(false);

        grille.add(creerCarteExport(
                "Membres",
                "Génère exports/membres.csv (UTF-8, séparateur ';', compatible Excel).",
                "⇩ Exporter membres.csv",
                this::exporterMembres
        ));
        grille.add(creerCarteExport(
                "Abonnements",
                "Génère exports/abonnements.csv avec formules, durées, expirations et montants.",
                "⇩ Exporter abonnements.csv",
                this::exporterAbonnements
        ));
        grille.add(creerCarteExport(
                "Paiements",
                "Génère exports/paiements.csv avec montants, modes (CB/Espèces/Virement) et dates.",
                "⇩ Exporter paiements.csv",
                this::exporterPaiements
        ));
        grille.add(creerCarteExport(
                "Passages & Accès",
                "Génère exports/presences.csv avec l'historique des accès autorisés et refusés.",
                "⇩ Exporter presences.csv",
                this::exporterPresences
        ));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(grille, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);
    }

    private JPanel creerCarteExport(String titre, String description, String texteBouton, Runnable action) {
        JPanel inner = new JPanel(new BorderLayout(0, 14));
        inner.setOpaque(false);

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(UiTheme.FONT_SUBTITLE);
        lblTitre.setForeground(UiTheme.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html>" + description + "</html>");
        lblDesc.setFont(UiTheme.FONT_BODY);
        lblDesc.setForeground(UiTheme.TEXT_MUTED);

        JButton btn = UiTheme.boutonPrincipal(texteBouton, UiTheme.PRIMARY);
        btn.addActionListener(e -> action.run());

        inner.add(lblTitre, BorderLayout.NORTH);
        inner.add(lblDesc, BorderLayout.CENTER);
        inner.add(btn, BorderLayout.SOUTH);
        return UiTheme.creerCarte(inner);
    }

    private void exporterMembres() {
        try {
            notifierSucces(exportCsvService.exporterMembres(
                    membreService.listerMembres(), Path.of("exports/membres.csv")));
        } catch (GymException ex) {
            afficherErreur(ex.getMessage());
        }
    }

    private void exporterAbonnements() {
        try {
            notifierSucces(exportCsvService.exporterAbonnements(
                    abonnementService.listerTous(), Path.of("exports/abonnements.csv")));
        } catch (GymException ex) {
            afficherErreur(ex.getMessage());
        }
    }

    private void exporterPaiements() {
        try {
            notifierSucces(exportCsvService.exporterPaiements(
                    paiementService.listerTous(), Path.of("exports/paiements.csv")));
        } catch (GymException ex) {
            afficherErreur(ex.getMessage());
        }
    }

    private void exporterPresences() {
        try {
            notifierSucces(exportCsvService.exporterPresences(
                    presenceService.listerToutes(), Path.of("exports/presences.csv")));
        } catch (GymException ex) {
            afficherErreur(ex.getMessage());
        }
    }

    private void ouvrirDossierExports() {
        try {
            Path dossier = Path.of("exports");
            if (!Files.exists(dossier)) {
                Files.createDirectories(dossier);
            }
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(dossier.toFile());
            } else {
                JOptionPane.showMessageDialog(this, dossier.toAbsolutePath().toString(),
                        "Dossier d'exports", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            afficherErreur("Impossible d'ouvrir le dossier : " + ex.getMessage());
        }
    }

    private void notifierSucces(Path path) {
        onMessage.accept("Export créé : " + path.toAbsolutePath());
        JOptionPane.showMessageDialog(this, "Fichier généré avec succès :\n" + path.toAbsolutePath(),
                "Export réussi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
