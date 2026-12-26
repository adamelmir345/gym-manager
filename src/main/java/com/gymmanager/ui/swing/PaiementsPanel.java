package com.gymmanager.ui.swing;

import com.gymmanager.model.Membre;
import com.gymmanager.model.Paiement;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.PaiementService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Vue historique des paiements (CB, Espèces, Virement).
 */
public class PaiementsPanel extends JPanel {

    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PaiementService paiementService;
    private final MembreService membreService;
    private final DefaultTableModel model;
    private final JLabel lblResume = new JLabel("Total encaissé : 0,00 €");

    public PaiementsPanel(PaiementService paiementService, MembreService membreService) {
        this.paiementService = paiementService;
        this.membreService = membreService;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.CONTENT_BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titres = new JPanel(new BorderLayout(0, 2));
        titres.setOpaque(false);
        titres.add(UiTheme.creerEntetePage("Historique des paiements"), BorderLayout.NORTH);
        lblResume.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblResume.setForeground(UiTheme.SUCCESS);
        titres.add(lblResume, BorderLayout.SOUTH);

        JButton btnActualiser = UiTheme.boutonSecondaire("↻ Actualiser");
        btnActualiser.addActionListener(e -> rafraichir());
        header.add(titres, BorderLayout.WEST);
        header.add(btnActualiser, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] colonnes = {"ID", "Abo", "Membre", "Montant", "Mode", "Date / Heure", "Libellé"};
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        UiTheme.stylerTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(1).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(175);
        table.getColumnModel().getColumn(6).setPreferredWidth(230);
        add(UiTheme.creerCarte(new JScrollPane(table)), BorderLayout.CENTER);
    }

    public void rafraichir() {
        List<Paiement> paiements = paiementService.listerTous();
        Map<Integer, String> noms = membreService.listerMembres().stream()
                .collect(Collectors.toMap(Membre::getId, Membre::getNomComplet, (a, b) -> a));

        model.setRowCount(0);
        for (Paiement p : paiements) {
            String nom = noms.getOrDefault(p.getMembreId(), "Inconnu");
            model.addRow(new Object[]{
                    p.getId(),
                    "#" + p.getAbonnementId(),
                    "#" + p.getMembreId() + " — " + nom,
                    String.format(Locale.FRANCE, "%.2f €", p.getMontant()),
                    p.getModePaiement(),
                    p.getDatePaiement().format(DT_FORMAT),
                    p.getLibelle()
            });
        }
        lblResume.setText(String.format(Locale.FRANCE,
                "Total encaissé : %.2f € (%d transaction(s))",
                paiementService.totalEncaisse(), paiements.size()));
    }
}
