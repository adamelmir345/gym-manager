package com.gymmanager.ui.swing;

import com.gymmanager.model.Abonnement;
import com.gymmanager.model.Membre;
import com.gymmanager.model.ResumeTableauDeBord;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.TableauDeBordService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Vue Tableau de bord : cartes KPI, graphiques Java2D et alertes d'expirations proches.
 */
public class DashboardPanel extends JPanel {

    private static final DateTimeFormatter JOUR_LABEL = DateTimeFormatter.ofPattern("dd/MM");

    private final TableauDeBordService tableauDeBordService;
    private final MembreService membreService;
    private final JLabel valMembresActifs = new JLabel("0");
    private final JLabel valAbonnementsActifs = new JLabel("0");
    private final JLabel valPassagesJour = new JLabel("0");
    private final JLabel valRevenus = new JLabel("0,00 €");
    private final DefaultTableModel modelExpirations;
    private final BarChartPanel chartPassages;
    private final RevenueBarPanel chartRevenus;

    public DashboardPanel(TableauDeBordService tableauDeBordService, MembreService membreService) {
        this.tableauDeBordService = tableauDeBordService;
        this.membreService = membreService;
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.CONTENT_BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // En-tête
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titres = new JPanel(new BorderLayout(0, 2));
        titres.setOpaque(false);
        titres.add(UiTheme.creerEntetePage("Tableau de bord"), BorderLayout.NORTH);
        JLabel dateLabel = new JLabel("Aperçu en temps réel · "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)));
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dateLabel.setForeground(UiTheme.TEXT_MUTED);
        titres.add(dateLabel, BorderLayout.SOUTH);

        JButton btnActualiser = UiTheme.boutonSecondaire("↻ Actualiser");
        btnActualiser.addActionListener(e -> rafraichir());
        top.add(titres, BorderLayout.WEST);
        top.add(btnActualiser, BorderLayout.EAST);

        // Cartes KPI
        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        kpis.add(UiTheme.creerCarteKpi("Membres actifs", valMembresActifs, "Inscrits actuellement", UiTheme.PRIMARY));
        kpis.add(UiTheme.creerCarteKpi("Abonnements actifs", valAbonnementsActifs, "En cours de validité", UiTheme.SUCCESS));
        kpis.add(UiTheme.creerCarteKpi("Passages du jour", valPassagesJour, "Accès autorisés aujourd'hui", UiTheme.WARNING));
        kpis.add(UiTheme.creerCarteKpi("Revenus actifs", valRevenus, "Total des abonnements actifs", UiTheme.PRIMARY));

        JPanel nord = new JPanel(new BorderLayout(0, 16));
        nord.setOpaque(false);
        nord.add(top, BorderLayout.NORTH);
        nord.add(kpis, BorderLayout.CENTER);
        add(nord, BorderLayout.NORTH);

        // Zone centrale : 2 graphiques + table des expirations
        chartPassages = new BarChartPanel();
        chartRevenus = new RevenueBarPanel();

        JPanel graphiques = new JPanel(new GridLayout(1, 2, 14, 0));
        graphiques.setOpaque(false);
        graphiques.setPreferredSize(new Dimension(0, 210));
        graphiques.add(UiTheme.creerCarte(envelopperGraphique("Passages autorisés (7 derniers jours)", chartPassages)));
        graphiques.add(UiTheme.creerCarte(envelopperGraphique("Répartition des revenus par formule", chartRevenus)));

        String[] colonnes = {"ID Abo", "Membre", "Type", "Date d'expiration", "Montant", "Statut"};
        modelExpirations = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(modelExpirations);
        UiTheme.stylerTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(UiTheme.rendererStatut());

        JPanel tableContainer = new JPanel(new BorderLayout(0, 8));
        tableContainer.setOpaque(false);
        JLabel titreSection = new JLabel(
                "⚠ Expirations proches (dans les " + TableauDeBordService.SEUIL_EXPIRATION_JOURS + " prochains jours)");
        titreSection.setFont(UiTheme.FONT_SUBTITLE);
        titreSection.setForeground(UiTheme.TEXT_PRIMARY);
        tableContainer.add(titreSection, BorderLayout.NORTH);
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(0, 16));
        centre.setOpaque(false);
        centre.add(graphiques, BorderLayout.NORTH);
        centre.add(UiTheme.creerCarte(tableContainer), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);
    }

    private JPanel envelopperGraphique(String titre, JPanel canvas) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        JLabel lbl = new JLabel(titre);
        lbl.setFont(UiTheme.FONT_SUBTITLE);
        lbl.setForeground(UiTheme.TEXT_PRIMARY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(canvas, BorderLayout.CENTER);
        return p;
    }

    public void rafraichir() {
        ResumeTableauDeBord r = tableauDeBordService.genererResume();
        Map<Integer, String> nomsMembres = membreService.listerMembres().stream()
                .collect(Collectors.toMap(Membre::getId, Membre::getNomComplet, (a, b) -> a));

        valMembresActifs.setText(String.valueOf(r.getMembresActifs()));
        valAbonnementsActifs.setText(String.valueOf(r.getAbonnementsActifs()));
        valPassagesJour.setText(String.valueOf(r.getPassagesAujourdhui()));
        valRevenus.setText(String.format(Locale.FRANCE, "%.2f €", r.getRevenusActifs()));

        Map<String, Integer> serie = new LinkedHashMap<>();
        r.getPassagesParJour().forEach((date, count) -> serie.put(date.format(JOUR_LABEL), count));
        chartPassages.setDonnees(serie);
        chartRevenus.setDonnees(r.getRevenusStandard(), r.getRevenusEtudiant());

        modelExpirations.setRowCount(0);
        for (Abonnement a : r.getExpirationsProches()) {
            String nom = nomsMembres.getOrDefault(a.getMembreId(), "#" + a.getMembreId());
            modelExpirations.addRow(new Object[]{
                    a.getId(),
                    "#" + a.getMembreId() + " — " + nom,
                    a.getLibelle(),
                    a.getDateExpiration(),
                    String.format(Locale.FRANCE, "%.2f €", a.getPrixTotal()),
                    a.getStatut()
            });
        }
    }

    /**
     * Graphique en barres simple (Java2D natif, anti-aliasé).
     */
    private static class BarChartPanel extends JPanel {
        private Map<String, Integer> donnees = new LinkedHashMap<>();

        BarChartPanel() {
            setOpaque(false);
        }

        void setDonnees(Map<String, Integer> donnees) {
            this.donnees = donnees;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (donnees.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int padBottom = 26;
            int padTop = 22;
            int maxVal = Math.max(1, donnees.values().stream().mapToInt(Integer::intValue).max().orElse(1));
            int count = donnees.size();
            int slotW = w / count;
            int barW = Math.min(34, Math.max(14, slotW - 18));

            g2.setColor(UiTheme.BORDER);
            g2.drawLine(0, h - padBottom, w, h - padBottom);

            int i = 0;
            for (Map.Entry<String, Integer> e : donnees.entrySet()) {
                int val = e.getValue();
                int usableH = h - padBottom - padTop;
                int barH = (int) ((val / (double) maxVal) * usableH);
                int x = i * slotW + (slotW - barW) / 2;
                int y = h - padBottom - barH;

                g2.setColor(val > 0 ? UiTheme.PRIMARY : new Color(226, 232, 240));
                g2.fillRoundRect(x, Math.min(y, h - padBottom - 4), barW, Math.max(barH, 4), 6, 6);

                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.setColor(UiTheme.TEXT_PRIMARY);
                String valTxt = String.valueOf(val);
                int tw = g2.getFontMetrics().stringWidth(valTxt);
                g2.drawString(valTxt, x + (barW - tw) / 2, Math.min(y, h - padBottom - 4) - 5);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.setColor(UiTheme.TEXT_MUTED);
                int lw = g2.getFontMetrics().stringWidth(e.getKey());
                g2.drawString(e.getKey(), x + (barW - lw) / 2, h - 8);
                i++;
            }
            g2.dispose();
        }
    }

    /**
     * Barres horizontales comparant les revenus Standard vs Étudiant.
     */
    private static class RevenueBarPanel extends JPanel {
        private double standard;
        private double etudiant;

        RevenueBarPanel() {
            setOpaque(false);
        }

        void setDonnees(double standard, double etudiant) {
            this.standard = standard;
            this.etudiant = etudiant;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double total = Math.max(0.01, standard + etudiant);
            int w = getWidth() - 10;

            dessinerLigne(g2, "Standard", standard, total, w, 30, UiTheme.PRIMARY);
            dessinerLigne(g2, "Étudiant", etudiant, total, w, 92, UiTheme.SUCCESS);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(UiTheme.TEXT_MUTED);
            int yFooter = Math.min(getHeight() - 6, 146);
            g2.drawString(String.format(Locale.FRANCE, "Total cumulé (abonnements non annulés) : %.2f €", standard + etudiant), 0, yFooter);

            g2.dispose();
        }

        private void dessinerLigne(Graphics2D g2, String label, double montant, double total,
                                   int w, int y, Color couleur) {
            double pct = (montant / total) * 100.0;
            g2.setFont(UiTheme.FONT_BOLD);
            g2.setColor(UiTheme.TEXT_PRIMARY);
            g2.drawString(label, 0, y);

            String droite = String.format(Locale.FRANCE, "%.2f € (%.0f%%)", montant, pct);
            int dw = g2.getFontMetrics().stringWidth(droite);
            g2.setColor(UiTheme.TEXT_MUTED);
            g2.drawString(droite, w - dw, y);

            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(0, y + 8, w, 18, 9, 9);

            int fillW = (int) Math.round((montant / total) * w);
            if (fillW > 0) {
                g2.setColor(couleur);
                g2.fillRoundRect(0, y + 8, Math.max(fillW, 12), 18, 9, 9);
            }
        }
    }
}
