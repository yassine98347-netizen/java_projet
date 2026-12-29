package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Charte graphique simple et commune aux écrans du Module 2.
 */
public final class Theme {

    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color PRIMARY_FONCE = new Color(0x1E40AF);
    public static final Color PRIMARY_CLAIR = new Color(0xDBEAFE);
    public static final Color FOND = new Color(0xF3F6FB);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDURE = new Color(0xE2E8F0);
    public static final Color TEXTE = new Color(0x0F172A);
    public static final Color TEXTE_SECONDAIRE = new Color(0x64748B);
    public static final Color SUCCES = new Color(0x15803D);
    public static final Color SUCCES_CLAIR = new Color(0xDCFCE7);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color DANGER_CLAIR = new Color(0xFEE2E2);
    public static final Color AVERTISSEMENT = new Color(0xB45309);
    public static final Color AVERTISSEMENT_CLAIR = new Color(0xFEF3C7);

    public static final Font POLICE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font POLICE_PETITE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font POLICE_GRAS = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font POLICE_TITRE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font POLICE_SOUS_TITRE = new Font("Segoe UI", Font.BOLD, 15);

    private Theme() {
    }

    /** Applique quelques polices par défaut aux composants Swing standards. */
    public static void installer() {
        UIManager.put("Label.font", POLICE);
        UIManager.put("Button.font", POLICE_GRAS);
        UIManager.put("TextField.font", POLICE);
        UIManager.put("TextArea.font", POLICE);
        UIManager.put("PasswordField.font", POLICE);
        UIManager.put("ComboBox.font", POLICE);
        UIManager.put("Table.font", POLICE);
        UIManager.put("TableHeader.font", POLICE_GRAS);
        UIManager.put("List.font", POLICE);
        UIManager.put("TabbedPane.font", POLICE_GRAS);
        UIManager.put("OptionPane.messageFont", POLICE);
        UIManager.put("OptionPane.buttonFont", POLICE_GRAS);
        UIManager.put("Menu.font", POLICE);
        UIManager.put("MenuItem.font", POLICE);
        UIManager.put("ToolTip.font", POLICE_PETITE);
    }

    public static JButton boutonPrimaire(String texte) {
        return new BoutonArrondi(texte, PRIMARY, new Color(0x1D4ED8), Color.WHITE, null);
    }

    public static JButton boutonSecondaire(String texte) {
        return new BoutonArrondi(texte, SURFACE, new Color(0xF1F5F9), TEXTE, BORDURE);
    }

    public static JButton boutonDanger(String texte) {
        return new BoutonArrondi(texte, DANGER, new Color(0xB91C1C), Color.WHITE, null);
    }

    public static JButton boutonClair(String texte) {
        return new BoutonArrondi(texte, PRIMARY_CLAIR, new Color(0xBFDBFE), PRIMARY_FONCE, null);
    }

    public static JTextField champTexte() {
        JTextField champ = new JTextField();
        champ.setFont(POLICE);
        champ.setForeground(TEXTE);
        champ.setBackground(SURFACE);
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return champ;
    }

    public static Border bordureCarte() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE, 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20));
    }

    public static void styliserTable(JTable table) {
        table.setFont(POLICE);
        table.setForeground(TEXTE);
        table.setBackground(SURFACE);
        table.setSelectionBackground(PRIMARY_CLAIR);
        table.setSelectionForeground(TEXTE);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDURE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(POLICE_GRAS);
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(TEXTE_SECONDAIRE);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDURE));
        if (header.getDefaultRenderer() instanceof DefaultTableCellRenderer) {
            ((DefaultTableCellRenderer) header.getDefaultRenderer())
                    .setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        }
    }

    /**
     * Bouton plat arrondi dessiné nous-mêmes pour un rendu identique
     * quel que soit le Look & Feel du système.
     */
    private static final class BoutonArrondi extends JButton {

        private static final long serialVersionUID = 1L;

        private final Color fond;
        private final Color fondSurvol;
        private final Color couleurTexte;
        private final Color couleurBordure;

        BoutonArrondi(String texte, Color fond, Color fondSurvol, Color couleurTexte, Color couleurBordure) {
            super(texte);
            this.fond = fond;
            this.fondSurvol = fondSurvol;
            this.couleurTexte = couleurTexte;
            this.couleurBordure = couleurBordure;
            setUI(new BasicButtonUI());
            setFont(POLICE_GRAS);
            setForeground(couleurTexte);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 17, 9, 17));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color couleurFond;
            if (!isEnabled()) {
                couleurFond = new Color(0xE2E8F0);
            } else if (getModel().isPressed()) {
                couleurFond = fondSurvol.darker();
            } else if (getModel().isRollover()) {
                couleurFond = fondSurvol;
            } else {
                couleurFond = fond;
            }
            g2.setColor(couleurFond);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            if (couleurBordure != null) {
                g2.setColor(couleurBordure);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();

            if (!isEnabled()) {
                setForeground(new Color(0x94A3B8));
            } else {
                setForeground(couleurTexte);
            }
            super.paintComponent(g);
        }
    }
}
