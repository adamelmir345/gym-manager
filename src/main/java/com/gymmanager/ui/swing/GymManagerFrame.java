package com.gymmanager.ui.swing;

import com.gymmanager.model.Utilisateur;
import com.gymmanager.service.AbonnementService;
import com.gymmanager.service.ExportCsvService;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.PaiementService;
import com.gymmanager.service.PresenceService;
import com.gymmanager.service.TableauDeBordService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fenêtre principale graphique (Swing) de GymManager.
 */
public class GymManagerFrame extends JFrame {

    private static final String VUE_DASHBOARD = "DASHBOARD";
    private static final String VUE_MEMBRES = "MEMBRES";
    private static final String VUE_ABONNEMENTS = "ABONNEMENTS";
    private static final String VUE_PAIEMENTS = "PAIEMENTS";
    private static final String VUE_PRESENCES = "PRESENCES";
    private static final String VUE_EXPORTS = "EXPORTS";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel zoneContenu = new JPanel(cardLayout);
    private final JLabel barreStatut = new JLabel("Prêt — Base SQLite connectée");
    private final Map<String, JButton> boutonsNav = new LinkedHashMap<>();
    private final Utilisateur utilisateur;
    private final Runnable onDeconnexion;
    private String vueActive = VUE_DASHBOARD;

    private final DashboardPanel dashboardPanel;
    private final MembresPanel membresPanel;
    private final AbonnementsPanel abonnementsPanel;
    private final PaiementsPanel paiementsPanel;
    private final PresencesPanel presencesPanel;

    public GymManagerFrame(Utilisateur utilisateur,
                           MembreService membreService,
                           AbonnementService abonnementService,
                           PaiementService paiementService,
                           PresenceService presenceService,
                           TableauDeBordService tableauDeBordService,
                           ExportCsvService exportCsvService,
                           Runnable onDeconnexion) {
        super("GymManager — Gestion de Salle de Sport");
        this.utilisateur = utilisateur;
        this.onDeconnexion = onDeconnexion;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        dashboardPanel = new DashboardPanel(tableauDeBordService, membreService);
        membresPanel = new MembresPanel(membreService, this::afficherStatut);
        abonnementsPanel = new AbonnementsPanel(abonnementService, membreService, paiementService, this::afficherStatut);
        paiementsPanel = new PaiementsPanel(paiementService, membreService);
        presencesPanel = new PresencesPanel(presenceService, membreService, this::afficherStatut);
        ExportPanel exportPanel = new ExportPanel(
                membreService, abonnementService, paiementService, presenceService, exportCsvService, this::afficherStatut);

        zoneContenu.add(dashboardPanel, VUE_DASHBOARD);
        zoneContenu.add(membresPanel, VUE_MEMBRES);
        zoneContenu.add(abonnementsPanel, VUE_ABONNEMENTS);
        zoneContenu.add(paiementsPanel, VUE_PAIEMENTS);
        zoneContenu.add(presencesPanel, VUE_PRESENCES);
        zoneContenu.add(exportPanel, VUE_EXPORTS);

        add(creerSidebar(), BorderLayout.WEST);
        add(zoneContenu, BorderLayout.CENTER);
        add(creerBarreStatut(), BorderLayout.SOUTH);

        afficherVue(VUE_DASHBOARD);
    }

    private JPanel creerSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(22, 12, 18, 12));

        JLabel logo = new JLabel("◆  GymManager");
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(new EmptyBorder(0, 10, 4, 10));

        JLabel sousLogo = new JLabel("Gestion & Abonnements");
        sousLogo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sousLogo.setForeground(new Color(148, 163, 184));
        sousLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sousLogo.setBorder(new EmptyBorder(0, 10, 24, 10));

        sidebar.add(logo);
        sidebar.add(sousLogo);

        ajouterBoutonNav(sidebar, VUE_DASHBOARD, "▦  Tableau de bord");
        ajouterBoutonNav(sidebar, VUE_MEMBRES, "◉  Membres");
        ajouterBoutonNav(sidebar, VUE_ABONNEMENTS, "◈  Abonnements");
        ajouterBoutonNav(sidebar, VUE_PAIEMENTS, "€  Paiements");
        ajouterBoutonNav(sidebar, VUE_PRESENCES, "✓  Passages & Accès");
        ajouterBoutonNav(sidebar, VUE_EXPORTS, "⇩  Exports CSV");

        sidebar.add(Box.createVerticalGlue());

        // Utilisateur connecté + déconnexion
        JLabel userLabel = new JLabel(utilisateur.getNomComplet() + " (" + utilisateur.getRole() + ")");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        userLabel.setForeground(UiTheme.SIDEBAR_TEXT);
        userLabel.setBorder(new EmptyBorder(0, 10, 8, 10));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(userLabel);

        JButton btnDeconnexion = new JButton("⎋  Déconnexion");
        btnDeconnexion.setHorizontalAlignment(SwingConstants.LEFT);
        btnDeconnexion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnDeconnexion.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDeconnexion.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnDeconnexion.setForeground(new Color(252, 165, 165));
        btnDeconnexion.setBackground(UiTheme.SIDEBAR_ACTIVE);
        btnDeconnexion.setOpaque(true);
        btnDeconnexion.setBorderPainted(false);
        btnDeconnexion.setFocusPainted(false);
        btnDeconnexion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDeconnexion.setBorder(new EmptyBorder(8, 14, 8, 14));
        btnDeconnexion.addActionListener(e -> {
            dispose();
            onDeconnexion.run();
        });
        sidebar.add(btnDeconnexion);

        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        JLabel version = new JLabel("v1.0.0 · Java 17 · SQLite");
        version.setFont(new Font("SansSerif", Font.PLAIN, 11));
        version.setForeground(new Color(100, 116, 139));
        version.setBorder(new EmptyBorder(0, 10, 0, 10));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(version);

        return sidebar;
    }

    private void ajouterBoutonNav(JPanel sidebar, String vueId, String libelle) {
        JButton btn = new JButton(libelle);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(UiTheme.FONT_BOLD);
        btn.setForeground(UiTheme.SIDEBAR_TEXT);
        btn.setBackground(UiTheme.SIDEBAR_BG);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.addActionListener(e -> afficherVue(vueId));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!vueId.equals(vueActive)) {
                    btn.setBackground(UiTheme.SIDEBAR_ACTIVE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!vueId.equals(vueActive)) {
                    btn.setBackground(UiTheme.SIDEBAR_BG);
                }
            }
        });

        boutonsNav.put(vueId, btn);
        sidebar.add(btn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
    }

    private JPanel creerBarreStatut() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                new EmptyBorder(6, 16, 6, 16)
        ));
        barreStatut.setFont(new Font("SansSerif", Font.PLAIN, 12));
        barreStatut.setForeground(UiTheme.TEXT_MUTED);
        panel.add(barreStatut, BorderLayout.WEST);
        return panel;
    }

    private void afficherVue(String vueId) {
        vueActive = vueId;
        for (Map.Entry<String, JButton> entry : boutonsNav.entrySet()) {
            boolean actif = entry.getKey().equals(vueId);
            JButton btn = entry.getValue();
            btn.setBackground(actif ? UiTheme.PRIMARY : UiTheme.SIDEBAR_BG);
            btn.setForeground(actif ? Color.WHITE : UiTheme.SIDEBAR_TEXT);
        }

        switch (vueId) {
            case VUE_DASHBOARD -> dashboardPanel.rafraichir();
            case VUE_MEMBRES -> membresPanel.rafraichir();
            case VUE_ABONNEMENTS -> abonnementsPanel.rafraichir();
            case VUE_PAIEMENTS -> paiementsPanel.rafraichir();
            case VUE_PRESENCES -> presencesPanel.rafraichir();
            default -> { }
        }
        cardLayout.show(zoneContenu, vueId);
    }

    private void afficherStatut(String message) {
        barreStatut.setText(message);
    }
}
