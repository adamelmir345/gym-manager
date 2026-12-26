package com.gymmanager.ui;

import java.util.Scanner;

/**
 * Utilitaire de saisie console sécurisée (évite les plantages sur entrées invalides).
 */
public class SaisieUtil {

    private final Scanner scanner;

    public SaisieUtil(Scanner scanner) {
        this.scanner = scanner;
    }

    public String lireTexte(String invite) {
        System.out.print(invite);
        return scanner.nextLine().trim();
    }

    public String lireTexteObligatoire(String invite) {
        while (true) {
            String valeur = lireTexte(invite);
            if (!valeur.isEmpty()) {
                return valeur;
            }
            System.out.println("  [!] Ce champ est obligatoire.");
        }
    }

    public String lireTexteAvecDefaut(String invite, String defaut) {
        String saisie = lireTexte(invite + " [" + defaut + "] : ");
        return saisie.isEmpty() ? defaut : saisie;
    }

    public int lireEntier(String invite) {
        while (true) {
            String saisie = lireTexte(invite);
            try {
                return Integer.parseInt(saisie);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Veuillez saisir un nombre entier valide.");
            }
        }
    }

    public int lireEntierEntre(String invite, int min, int max) {
        while (true) {
            int valeur = lireEntier(invite);
            if (valeur >= min && valeur <= max) {
                return valeur;
            }
            System.out.printf("  [!] Choix invalide. Saisissez un nombre entre %d et %d.%n", min, max);
        }
    }

    public void pause() {
        System.out.print("\nAppuyez sur Entrée pour continuer...");
        scanner.nextLine();
    }
}
