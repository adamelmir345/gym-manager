package com.gymmanager.ui.swing;

import com.gymmanager.exception.GymException;
import com.gymmanager.model.Utilisateur;
import com.gymmanager.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Fenêtre de connexion modale affichée avant l'ouverture de GymManager.
 */
public class LoginDialog extends JDialog {

    private final AuthService authService;
    private final JTextField champUser = new JTextField("admin");
    private final JPasswordField champPass = new JPasswordField();
    private final JLabel lblErreur = new JLabel(" ", SwingConstants.CENTER);
    private Utilisateur utilisateurConnecte;

    public LoginDialog(AuthService authService) {
        super((java.awt.Frame) null, "Connexion — GymManager", true);
        this.authService = authService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(400, 330);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(24, 28, 22, 28));

        // En-tête
        JPanel entete = new JPanel(new BorderLayout(0, 4));
        entete.setOpaque(false);
        JLabel titre = new JLabel("◆  GymManager", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        titre.setForeground(UiTheme.TEXT_PRIMARY);
        JLabel sous = new JLabel("Identifiez-vous pour accéder au tableau de bord", SwingConstants.CENTER);
        sous.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sous.setForeground(UiTheme.TEXT_MUTED);
        entete.add(titre, BorderLayout.NORTH);
        entete.add(sous, BorderLayout.SOUTH);
        root.add(entete, BorderLayout.NORTH);

        // Formulaire
        JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
        form.setOpaque(false);
        JLabel lblU = new JLabel("Identifiant");
        lblU.setFont(UiTheme.FONT_BOLD);
        champUser.setFont(UiTheme.FONT_BODY);
        champUser.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JLabel lblP = new JLabel("Mot de passe");
        lblP.setFont(UiTheme.FONT_BOLD);
        champPass.setFont(UiTheme.FONT_BODY);
        champPass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(6, 10, 6, 10)
        ));
        form.add(lblU);
        form.add(champUser);
        form.add(lblP);
        form.add(champPass);
        root.add(form, BorderLayout.CENTER);

        // Pied : erreur + bouton + indice démo
        JPanel bas = new JPanel(new BorderLayout(0, 8));
        bas.setOpaque(false);
        lblErreur.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblErreur.setForeground(UiTheme.DANGER);

        JButton btnConnexion = UiTheme.boutonPrincipal("Se connecter", UiTheme.PRIMARY);
        btnConnexion.addActionListener(e -> tenterConnexion());
        getRootPane().setDefaultButton(btnConnexion);

        JLabel hint = new JLabel("Compte démo : admin / admin123", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(UiTheme.TEXT_MUTED);

        bas.add(lblErreur, BorderLayout.NORTH);
        bas.add(btnConnexion, BorderLayout.CENTER);
        bas.add(hint, BorderLayout.SOUTH);
        root.add(bas, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void tenterConnexion() {
        try {
            String user = champUser.getText();
            String pass = new String(champPass.getPassword());
            utilisateurConnecte = authService.authentifier(user, pass);
            dispose();
        } catch (GymException ex) {
            lblErreur.setText(ex.getMessage());
            champPass.setText("");
            champPass.requestFocusInWindow();
        }
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }
}
