package com.gymmanager.ui.swing;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Palette, polices et composants Swing harmonisés pour GymManager.
 */
public final class UiTheme {

    public static final Color SIDEBAR_BG = new Color(30, 41, 59);       // Slate 800
    public static final Color SIDEBAR_ACTIVE = new Color(51, 65, 85);   // Slate 700
    public static final Color SIDEBAR_TEXT = new Color(226, 232, 240);  // Slate 200
    public static final Color CONTENT_BG = new Color(241, 245, 249);    // Slate 100
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // Slate 900
    public static final Color TEXT_MUTED = new Color(100, 116, 139);    // Slate 500

    public static final Color PRIMARY = new Color(37, 99, 235);         // Blue 600
    public static final Color SUCCESS = new Color(22, 163, 74);         // Green 600
    public static final Color SUCCESS_BG = new Color(220, 252, 231);
    public static final Color WARNING = new Color(217, 119, 6);         // Amber 600
    public static final Color DANGER = new Color(220, 38, 38);          // Red 600
    public static final Color DANGER_BG = new Color(254, 226, 226);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 26);

    private UiTheme() {
    }

    public static JButton boutonPrincipal(String texte, Color couleurFond) {
        JButton btn = new JButton(texte);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(couleurFond);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton boutonSecondaire(String texte) {
        JButton btn = new JButton(texte);
        btn.setFont(FONT_BODY);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    public static JPanel creerCarte(JComponent contenu) {
        JPanel carte = new JPanel(new BorderLayout());
        carte.setBackground(CARD_BG);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 18, 16, 18)
        ));
        carte.add(contenu, BorderLayout.CENTER);
        return carte;
    }

    public static JPanel creerCarteKpi(String titre, JLabel labelValeur, String sousTitre, Color accent) {
        JPanel inner = new JPanel(new BorderLayout(0, 6));
        inner.setOpaque(false);

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(FONT_BODY);
        lblTitre.setForeground(TEXT_MUTED);

        labelValeur.setFont(FONT_KPI);
        labelValeur.setForeground(accent);

        JLabel lblSous = new JLabel(sousTitre);
        lblSous.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSous.setForeground(TEXT_MUTED);

        inner.add(lblTitre, BorderLayout.NORTH);
        inner.add(labelValeur, BorderLayout.CENTER);
        inner.add(lblSous, BorderLayout.SOUTH);

        JPanel carte = creerCarte(inner);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(14, 16, 14, 16)
                )
        ));
        return carte;
    }

    public static JLabel creerEntetePage(String titre) {
        JLabel label = new JLabel(titre);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static void stylerTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);
    }

    /**
     * Renderer coloré pour les colonnes de statut (ACTIF, EXPIRE, INACTIF, AUTORISÉ, REFUSÉ).
     */
    public static DefaultTableCellRenderer rendererStatut() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(FONT_BOLD);
                if (!isSelected && value != null) {
                    String txt = value.toString().toUpperCase();
                    if (txt.contains("ACTIF") || txt.contains("AUTORIS")) {
                        cell.setForeground(SUCCESS);
                    } else if (txt.contains("EXPIRE") || txt.contains("REFUS") || txt.contains("ANNUL") || txt.contains("INACTIF")) {
                        cell.setForeground(DANGER);
                    } else {
                        cell.setForeground(WARNING);
                    }
                }
                return cell;
            }
        };
    }
}
