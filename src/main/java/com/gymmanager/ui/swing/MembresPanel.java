package com.gymmanager.ui.swing;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Membre;
import com.gymmanager.model.StatutMembre;
import com.gymmanager.service.MembreService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * Vue CRUD pour la gestion des membres avec recherche en direct et filtre de statut.
 */
public class MembresPanel extends JPanel {

    private final MembreService membreService;
    private final Consumer<String> onMessage;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField champRecherche = new JTextField(18);
    private final JComboBox<String> filtreStatut = new JComboBox<>(new String[]{"Tous", "Actifs", "Inactifs"});
    private final JLabel lblCompteur = new JLabel("0 membre(s)");

    public MembresPanel(MembreService membreService, Consumer<String> onMessage) {
        this.membreService = membreService;
        this.onMessage = onMessage;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.CONTENT_BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // En-tête + recherche en direct + filtre
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titres = new JPanel(new BorderLayout(0, 2));
        titres.setOpaque(false);
        titres.add(UiTheme.creerEntetePage("Gestion des membres"), BorderLayout.NORTH);
        lblCompteur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCompteur.setForeground(UiTheme.TEXT_MUTED);
        titres.add(lblCompteur, BorderLayout.SOUTH);
        header.add(titres, BorderLayout.WEST);

        JPanel recherchePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        recherchePanel.setOpaque(false);
        champRecherche.setFont(UiTheme.FONT_BODY);
        champRecherche.setToolTipText("Filtrer par nom, prénom ou email");
        champRecherche.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                rafraichir();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                rafraichir();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                rafraichir();
            }
        });
        filtreStatut.setFont(UiTheme.FONT_BODY);
        filtreStatut.addActionListener(e -> rafraichir());

        recherchePanel.add(new JLabel("Statut :"));
        recherchePanel.add(filtreStatut);
        recherchePanel.add(new JLabel("Recherche :"));
        recherchePanel.add(champRecherche);
        header.add(recherchePanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Tableau + double-clic pour modifier
        String[] colonnes = {"ID", "Nom", "Prénom", "Email", "Téléphone", "Inscription", "Statut"};
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        UiTheme.stylerTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(6).setCellRenderer(UiTheme.rendererStatut());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    modifierSelection();
                }
            }
        });
        add(UiTheme.creerCarte(new JScrollPane(table)), BorderLayout.CENTER);

        // Boutons d'actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        JButton btnAjouter = UiTheme.boutonPrincipal("+ Ajouter", UiTheme.PRIMARY);
        JButton btnModifier = UiTheme.boutonSecondaire("Modifier");
        JButton btnDesactiver = UiTheme.boutonPrincipal("Désactiver", UiTheme.DANGER);
        JButton btnReactiver = UiTheme.boutonPrincipal("Réactiver", UiTheme.SUCCESS);

        btnAjouter.addActionListener(e -> ouvrirFormulaire(null));
        btnModifier.addActionListener(e -> modifierSelection());
        btnDesactiver.addActionListener(e -> changerStatutSelection(false));
        btnReactiver.addActionListener(e -> changerStatutSelection(true));

        actions.add(btnAjouter);
        actions.add(btnModifier);
        actions.add(btnDesactiver);
        actions.add(btnReactiver);
        add(actions, BorderLayout.SOUTH);
    }

    public void rafraichir() {
        List<Membre> membres = membreService.rechercherMembres(champRecherche.getText());
        String filtre = (String) filtreStatut.getSelectedItem();

        model.setRowCount(0);
        int affiches = 0;
        for (Membre m : membres) {
            if ("Actifs".equals(filtre) && m.getStatut() != StatutMembre.ACTIF) {
                continue;
            }
            if ("Inactifs".equals(filtre) && m.getStatut() != StatutMembre.INACTIF) {
                continue;
            }
            model.addRow(new Object[]{
                    m.getId(),
                    m.getNom(),
                    m.getPrenom(),
                    m.getEmail(),
                    m.getTelephone(),
                    m.getDateInscription(),
                    m.getStatut()
            });
            affiches++;
        }
        lblCompteur.setText(affiches + " membre(s) affiché(s) · double-cliquez une ligne pour modifier");
    }

    private Integer getIdSelectionne() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez d'abord sélectionner un membre.",
                    "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    private void modifierSelection() {
        Integer id = getIdSelectionne();
        if (id == null) {
            return;
        }
        ouvrirFormulaire(membreService.trouverParId(id));
    }

    private void ouvrirFormulaire(Membre existant) {
        JTextField tfNom = new JTextField(existant != null ? existant.getNom() : "", 18);
        JTextField tfPrenom = new JTextField(existant != null ? existant.getPrenom() : "", 18);
        JTextField tfEmail = new JTextField(existant != null ? existant.getEmail() : "", 18);
        JTextField tfTel = new JTextField(existant != null ? existant.getTelephone() : "", 18);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Nom :"));
        form.add(tfNom);
        form.add(new JLabel("Prénom :"));
        form.add(tfPrenom);
        form.add(new JLabel("Email :"));
        form.add(tfEmail);
        form.add(new JLabel("Téléphone :"));
        form.add(tfTel);

        String titre = existant == null ? "Nouveau membre" : "Modifier le membre #" + existant.getId();
        int res = JOptionPane.showConfirmDialog(this, form, titre,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            if (existant == null) {
                Membre cree = membreService.ajouterMembre(
                        tfNom.getText(), tfPrenom.getText(), tfEmail.getText(), tfTel.getText());
                onMessage.accept("Membre ajouté : " + cree.getNomComplet() + " (#" + cree.getId() + ")");
            } else {
                membreService.modifierMembre(
                        existant.getId(), tfNom.getText(), tfPrenom.getText(), tfEmail.getText(), tfTel.getText());
                onMessage.accept("Membre #" + existant.getId() + " mis à jour.");
            }
            rafraichir();
        } catch (GymException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changerStatutSelection(boolean activer) {
        Integer id = getIdSelectionne();
        if (id == null) {
            return;
        }
        try {
            if (activer) {
                membreService.reactiverMembre(id);
                onMessage.accept("Membre #" + id + " réactivé.");
            } else {
                membreService.desactiverMembre(id);
                onMessage.accept("Membre #" + id + " désactivé (suppression logique).");
            }
            rafraichir();
        } catch (GymException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
