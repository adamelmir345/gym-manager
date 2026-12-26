package com.gymmanager;

import com.gymmanager.dao.AbonnementDao;
import com.gymmanager.dao.DatabaseManager;
import com.gymmanager.dao.MembreDao;
import com.gymmanager.dao.PaiementDao;
import com.gymmanager.dao.PresenceDao;
import com.gymmanager.dao.UtilisateurDao;
import com.gymmanager.model.Utilisateur;
import com.gymmanager.service.AbonnementService;
import com.gymmanager.service.AuthService;
import com.gymmanager.service.ExportCsvService;
import com.gymmanager.service.MembreService;
import com.gymmanager.service.PaiementService;
import com.gymmanager.service.PresenceService;
import com.gymmanager.service.TableauDeBordService;
import com.gymmanager.ui.ConsoleUI;
import com.gymmanager.ui.swing.GymManagerFrame;
import com.gymmanager.ui.swing.LoginDialog;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Point d'entrée principal de l'application GymManager.
 * Lance l'interface graphique Swing (avec écran de connexion) par défaut,
 * ou le mode console avec l'argument --cli.
 */
public class Main {

    public static void main(String[] args) {
        DatabaseManager databaseManager = new DatabaseManager();
        databaseManager.initialiser(true);

        UtilisateurDao utilisateurDao = new UtilisateurDao(databaseManager);
        MembreDao membreDao = new MembreDao(databaseManager);
        AbonnementDao abonnementDao = new AbonnementDao(databaseManager);
        PaiementDao paiementDao = new PaiementDao(databaseManager);
        PresenceDao presenceDao = new PresenceDao(databaseManager);

        AuthService authService = new AuthService(utilisateurDao);
        MembreService membreService = new MembreService(membreDao);
        AbonnementService abonnementService = new AbonnementService(abonnementDao, membreDao);
        PaiementService paiementService = new PaiementService(paiementDao);
        PresenceService presenceService = new PresenceService(presenceDao, membreDao, abonnementService);
        TableauDeBordService tableauDeBordService = new TableauDeBordService(membreDao, abonnementService, presenceDao);
        ExportCsvService exportCsvService = new ExportCsvService();

        boolean modeConsole = args.length > 0 && "--cli".equalsIgnoreCase(args[0]);
        if (modeConsole) {
            new ConsoleUI(
                    membreService,
                    abonnementService,
                    presenceService,
                    tableauDeBordService,
                    exportCsvService
            ).demarrer();
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Conserve le thème par défaut si indisponible.
            }
            ouvrirSession(authService, membreService, abonnementService, paiementService,
                    presenceService, tableauDeBordService, exportCsvService);
        });
    }

    private static void ouvrirSession(AuthService authService,
                                      MembreService membreService,
                                      AbonnementService abonnementService,
                                      PaiementService paiementService,
                                      PresenceService presenceService,
                                      TableauDeBordService tableauDeBordService,
                                      ExportCsvService exportCsvService) {
        LoginDialog login = new LoginDialog(authService);
        login.setVisible(true);
        Utilisateur user = login.getUtilisateurConnecte();
        if (user == null) {
            System.exit(0);
            return;
        }
        GymManagerFrame frame = new GymManagerFrame(
                user,
                membreService,
                abonnementService,
                paiementService,
                presenceService,
                tableauDeBordService,
                exportCsvService,
                () -> ouvrirSession(authService, membreService, abonnementService, paiementService,
                        presenceService, tableauDeBordService, exportCsvService)
        );
        frame.setVisible(true);
    }
}
