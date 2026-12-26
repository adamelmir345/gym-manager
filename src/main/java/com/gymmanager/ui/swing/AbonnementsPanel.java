package com.gymmanager.ui.swing;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.ModePaiement;
import com.gymmanager.model.StatutAbonnement;
import com.gymmanager.model.TypeAbonnement;
import com.gymmanager.service.AbonnementService;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.PaiementService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Vue de gestion des abonnements : filtres par statut, noms des membres et reçu.
 */
public class AbonnementsPanel extends JPanel {

    private final AbonnementService abonnementService;
    private final MembreService membreService;
    private final PaiementService paiementService;
    private final Consumer<String> onMessage;
    private final DefaultTableModel model;
    private final JTable table;
    private final JComboBox<String> filtreStatut = new JComboBox<>(
            new String[]{"Tous", "Actifs", "Expirés", "Annulés"});
    private final JLabel lblCompteur = new JLabel("0 abonnement(s)");

    public AbonnementsPanel(AbonnementService abonnementService,
                            MembreService membreService,
                            PaiementService paiementService,
                            Consumer<String> onMessage) {
        this.abonnementService = abonnementService;
        this.membreService = membreService;
        this.paiementService = paiementService;
        this.onMessage = onMessage;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.CONTENT_BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titres = new JPanel(new BorderLayout(0, 2));
        titres.setOpaque(false);
        titres.add(UiTheme.creerEntetePage("Gestion des abonnements"), BorderLayout.NORTH);
        lblCompteur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCompteur.setForeground(UiTheme.TEXT_MUTED);
        titres.add(lblCompteur, BorderLayout.SOUTH);
        header.add(titres, BorderLayout.WEST);

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        droite.setOpaque(false);
        filtreStatut.setFont(UiTheme.FONT_BODY);
        filtreStatut.addActionListener(e -> rafraichir());
        JButton btnActualiser = UiTheme.boutonSecondaire("↻ Actualiser");
        btnActualiser.addActionListener(e -> rafraichir());
        droite.add(new JLabel("Statut :"));
        droite.add(filtreStatut);
        droite.add(btnActualiser);
        header.add(droite, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] colonnes = {"ID", "Membre", "Type", "Début", "Expiration", "Durée", "Total", "Statut"};
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        UiTheme.stylerTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(7).setCellRenderer(UiTheme.rendererStatut());
        add(UiTheme.creerCarte(new JScrollPane(table)), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        JButton btnSouscrire = UiTheme.boutonPrincipal("+ Souscrire", UiTheme.PRIMARY);
        JButton btnRenouveler = UiTheme.boutonPrincipal("Renouveler", UiTheme.SUCCESS);
        JButton btnAnnuler = UiTheme.boutonPrincipal("Annuler", UiTheme.DANGER);

        btnSouscrire.addActionListener(e -> ouvrirDialogueSouscription());
        btnRenouveler.addActionListener(e -> ouvrirDialogueRenouvellement());
        btnAnnuler.addActionListener(e -> annulerSelection());

        actions.add(btnSouscrire);
        actions.add(btnRenouveler);
        actions.add(btnAnnuler);
        add(actions, BorderLayout.SOUTH);
    }

    public void rafraichir() {
        List<Abonnement> abonnements = abonnementService.listerTous();
        Map<Integer, String> noms = membreService.listerMembres().stream()
                .collect(Collectors.toMap(Membre::getId, Membre::getNomComplet, (a, b) -> a));
        String filtre = (String) filtreStatut.getSelectedItem();

        model.setRowCount(0);
        int affiches = 0;
        for (Abonnement a : abonnements) {
            if ("Actifs".equals(filtre) && a.getStatut() != StatutAbonnement.ACTIF) {
                continue;
            }
            if ("Expirés".equals(filtre) && a.getStatut() != StatutAbonnement.EXPIRE) {
                continue;
            }
            if ("Annulés".equals(filtre) && a.getStatut() != StatutAbonnement.ANNULE) {
                continue;
            }
            String nomMembre = noms.getOrDefault(a.getMembreId(), "Inconnu");
            model.addRow(new Object[]{
                    a.getId(),
                    "#" + a.getMembreId() + " — " + nomMembre,
                    a.getLibelle(),
                    a.getDateDebut(),
                    a.getDateExpiration(),
                    a.getDureeMois() + " mois",
                    String.format(Locale.FRANCE, "%.2f €", a.getPrixTotal()),
                    a.getStatut()
            });
            affiches++;
        }
        lblCompteur.setText(affiches + " abonnement(s) affiché(s)");
    }

    private void ouvrirDialogueSouscription() {
        List<Membre> membres = membreService.listerMembres();
        if (membres.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ajoutez d'abord un membre.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JComboBox<Membre> cbMembre = new JComboBox<>(membres.toArray(new Membre[0]));
        JComboBox<String> cbType = new JComboBox<>(new String[]{
                "STANDARD (39,90 €/mois)", "ETUDIANT (24,90 €/mois)"
        });
        JSpinner spDuree = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));
        JComboBox<ModePaiement> cbMode = new JComboBox<>(ModePaiement.values());

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Membre :"));
        form.add(cbMembre);
        form.add(new JLabel("Formule :"));
        form.add(cbType);
        form.add(new JLabel("Durée (mois) :"));
        form.add(spDuree);
        form.add(new JLabel("Mode de paiement :"));
        form.add(cbMode);

        int res = JOptionPane.showConfirmDialog(this, form, "Nouvel abonnement",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Membre selection = (Membre) cbMembre.getSelectedItem();
            String codeType = cbType.getSelectedIndex() == 0 ? TypeAbonnement.STANDARD : TypeAbonnement.ETUDIANT;
            int duree = (Integer) spDuree.getValue();
            ModePaiement mode = (ModePaiement) cbMode.getSelectedItem();
            Abonnement cree = abonnementService.souscrire(selection.getId(), codeType, duree);
            paiementService.enregistrer(cree.getId(), selection.getId(), cree.getPrixTotal(), mode,
                    "Souscription " + cree.getLibelle() + " (" + duree + " mois)");
            onMessage.accept("Abonnement #" + cree.getId() + " créé + paiement " + mode + " enregistré.");
            afficherRecu("Attestation de souscription", selection.getNomComplet(), cree, mode, cree.getPrixTotal());
            rafraichir();
        } catch (GymException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ouvrirDialogueRenouvellement() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un abonnement à renouveler.",
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int aboId = (Integer) model.getValueAt(row, 0);
        String membreTxt = String.valueOf(model.getValueAt(row, 1));
        JSpinner spDuree = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));
        JComboBox<ModePaiement> cbMode = new JComboBox<>(ModePaiement.values());
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Mois supplémentaires :"));
        form.add(spDuree);
        form.add(new JLabel("Mode de paiement :"));
        form.add(cbMode);

        int res = JOptionPane.showConfirmDialog(this, form, "Renouveler l'abonnement #" + aboId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int duree = (Integer) spDuree.getValue();
            ModePaiement mode = (ModePaiement) cbMode.getSelectedItem();
            Abonnement maj = abonnementService.renouveler(aboId, duree);
            double montantAjoute = maj.calculerPrix(duree);
            paiementService.enregistrer(maj.getId(), maj.getMembreId(), montantAjoute, mode,
                    "Renouvellement " + maj.getLibelle() + " (+" + duree + " mois)");
            onMessage.accept("Abonnement #" + aboId + " renouvelé + paiement " + mode + " enregistré.");
            afficherRecu("Attestation de renouvellement", membreTxt, maj, mode, montantAjoute);
            rafraichir();
        } catch (GymException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherRecu(String titre, String nomMembre, Abonnement abo, ModePaiement mode, double montantPaye) {
        String message = String.format(Locale.FRANCE,
                """
                %s
                --------------------------------
                Abonnement    : #%d (%s)
                Membre        : %s
                Début         : %s
                Expiration    : %s
                Durée         : %d mois
                Montant payé  : %.2f € (%s)
                Total cumulé  : %.2f €
                Statut        : %s
                """,
                titre, abo.getId(), abo.getLibelle(), nomMembre,
                abo.getDateDebut(), abo.getDateExpiration(),
                abo.getDureeMois(), montantPaye, mode, abo.getPrixTotal(), abo.getStatut()
        );
        JOptionPane.showMessageDialog(this, message, titre, JOptionPane.INFORMATION_MESSAGE);
    }

    private void annulerSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un abonnement à annuler.",
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int aboId = (Integer) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer l'annulation de l'abonnement #" + aboId + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            abonnementService.annuler(aboId);
            onMessage.accept("Abonnement #" + aboId + " annulé.");
            rafraichir();
        } catch (GymException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
