package com.gymmanager.ui.swing;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Membre;
import com.gymmanager.model.Presence;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.PresenceService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Vue de contrôle d'accès et historique des passages avec noms des membres.
 */
public class PresencesPanel extends JPanel {

    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PresenceService presenceService;
    private final MembreService membreService;
    private final Consumer<String> onMessage;
    private final JComboBox<Membre> cbMembre = new JComboBox<>();
    private final JLabel bandeauResultat = new JLabel(
            "Sélectionnez un membre pour vérifier automatiquement son accès", SwingConstants.CENTER);
    private final DefaultTableModel model;

    public PresencesPanel(PresenceService presenceService,
                          MembreService membreService,
                          Consumer<String> onMessage) {
        this.presenceService = presenceService;
        this.membreService = membreService;
        this.onMessage = onMessage;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.CONTENT_BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // Zone de scan / contrôle
        JPanel controleInner = new JPanel(new BorderLayout(0, 12));
        controleInner.setOpaque(false);

        JPanel barreScan = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barreScan.setOpaque(false);
        JLabel lbl = new JLabel("Membre :");
        lbl.setFont(UiTheme.FONT_BOLD);
        cbMembre.setFont(UiTheme.FONT_BODY);
        JButton btnVerifier = UiTheme.boutonPrincipal("✓ Vérifier & Enregistrer le passage", UiTheme.PRIMARY);
        btnVerifier.addActionListener(e -> enregistrerPassage());
        barreScan.add(lbl);
        barreScan.add(cbMembre);
        barreScan.add(btnVerifier);

        bandeauResultat.setOpaque(true);
        bandeauResultat.setFont(UiTheme.FONT_SUBTITLE);
        bandeauResultat.setBackground(new Color(248, 250, 252));
        bandeauResultat.setForeground(UiTheme.TEXT_MUTED);
        bandeauResultat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(12, 16, 12, 16)
        ));

        controleInner.add(barreScan, BorderLayout.NORTH);
        controleInner.add(bandeauResultat, BorderLayout.CENTER);

        JPanel nord = new JPanel(new BorderLayout(0, 14));
        nord.setOpaque(false);
        nord.add(UiTheme.creerEntetePage("Passages & contrôle d'accès"), BorderLayout.NORTH);
        nord.add(UiTheme.creerCarte(controleInner), BorderLayout.CENTER);
        add(nord, BorderLayout.NORTH);

        // Historique des passages
        String[] colonnes = {"ID", "Membre", "Date / Heure", "Résultat", "Motif"};
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        UiTheme.stylerTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(3).setCellRenderer(UiTheme.rendererStatut());
        add(UiTheme.creerCarte(new JScrollPane(table)), BorderLayout.CENTER);
    }

    public void rafraichir() {
        Integer selectedId = cbMembre.getSelectedItem() instanceof Membre m ? m.getId() : null;
        cbMembre.removeAllItems();
        List<Membre> membres = membreService.listerMembres();
        Map<Integer, String> noms = membres.stream()
                .collect(Collectors.toMap(Membre::getId, Membre::getNomComplet, (a, b) -> a));

        for (Membre m : membres) {
            cbMembre.addItem(m);
            if (selectedId != null && selectedId.equals(m.getId())) {
                cbMembre.setSelectedItem(m);
            }
        }

        model.setRowCount(0);
        for (Presence p : presenceService.listerRecentes(30)) {
            String nom = noms.getOrDefault(p.getMembreId(), "Inconnu");
            model.addRow(new Object[]{
                    p.getId(),
                    "#" + p.getMembreId() + " — " + nom,
                    p.getDateHeure().format(DT_FORMAT),
                    p.isAccesAutorise() ? "AUTORISÉ" : "REFUSÉ",
                    p.getMotif()
            });
        }
    }

    private void enregistrerPassage() {
        Membre selection = (Membre) cbMembre.getSelectedItem();
        if (selection == null) {
            return;
        }
        try {
            Presence p = presenceService.enregistrerPassage(selection.getId());
            if (p.isAccesAutorise()) {
                bandeauResultat.setBackground(UiTheme.SUCCESS_BG);
                bandeauResultat.setForeground(UiTheme.SUCCESS);
                bandeauResultat.setText("✓ ACCÈS AUTORISÉ — " + selection.getNomComplet() + " (" + p.getMotif() + ")");
            } else {
                bandeauResultat.setBackground(UiTheme.DANGER_BG);
                bandeauResultat.setForeground(UiTheme.DANGER);
                bandeauResultat.setText("✕ ACCÈS REFUSÉ — " + selection.getNomComplet() + " (" + p.getMotif() + ")");
            }
            onMessage.accept("Passage enregistré pour " + selection.getNomComplet() + ".");
            rafraichir();
        } catch (GymException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
