package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import dao.boutiqueEntities.Boutique;

/**
 * Dialogue de choix de la boutique active lorsqu'un propriétaire en possède plusieurs.
 * Le dialogue ne modifie pas la Session lui-même : il retourne la boutique choisie
 * (ou null si annulation).
 */
public class SelecteurBoutique extends JDialog {

    private static final long serialVersionUID = 1L;

    private final List<Boutique> boutiques;
    private final Boutique boutiqueActive;
    private JList<Boutique> liste;
    private JButton boutonChoisir;
    private Boutique selection;

    private SelecteurBoutique(Window parent, List<Boutique> boutiques, Boutique active) {
        super(parent, "Choisir la boutique active", ModalityType.APPLICATION_MODAL);
        this.boutiques = boutiques != null ? new ArrayList<>(boutiques) : new ArrayList<>();
        this.boutiqueActive = active;
        construireInterface();
    }

    /**
     * Affiche le sélecteur et retourne la boutique choisie, ou null si l'utilisateur annule.
     */
    public static Boutique choisir(Window parent, List<Boutique> boutiques, Boutique active) {
        if (boutiques == null || boutiques.isEmpty()) {
            return null;
        }
        SelecteurBoutique dialogue = new SelecteurBoutique(parent, boutiques, active);
        dialogue.setVisible(true);
        return dialogue.selection;
    }

    public Boutique getBoutiqueSelectionnee() {
        return selection;
    }

    private void construireInterface() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(Theme.FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel carte = new JPanel(new BorderLayout());
        carte.setBackground(Theme.SURFACE);
        carte.setBorder(Theme.bordureCarte());
        carte.setPreferredSize(new Dimension(520, 500));

        // En-tête
        JPanel entete = new JPanel();
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        entete.setOpaque(false);
        JLabel titre = new JLabel("Sur quelle boutique travailler ?");
        titre.setFont(Theme.POLICE_TITRE.deriveFont(19f));
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sousTitre = new JLabel("<html>Vous pourrez changer de boutique active à tout moment<br>depuis la fenêtre principale.</html>");
        sousTitre.setFont(Theme.POLICE);
        sousTitre.setForeground(Theme.TEXTE_SECONDAIRE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        entete.add(titre);
        entete.add(Box.createVerticalStrut(4));
        entete.add(sousTitre);
        entete.add(Box.createVerticalStrut(14));
        carte.add(entete, BorderLayout.NORTH);

        // Liste
        DefaultListModel<Boutique> modele = new DefaultListModel<>();
        int indexInitial = 0;
        for (int i = 0; i < boutiques.size(); i++) {
            Boutique b = boutiques.get(i);
            modele.addElement(b);
            if (app.Session.memeBoutique(b, boutiqueActive)) {
                indexInitial = i;
            }
        }
        liste = new JList<>(modele);
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setCellRenderer(new RendererBoutique());
        liste.setBackground(Theme.SURFACE);
        liste.setFixedCellHeight(68);
        liste.setBorder(BorderFactory.createEmptyBorder());

        JPanel conteneurListe = new JPanel(new BorderLayout());
        conteneurListe.setBackground(Theme.SURFACE);
        conteneurListe.setBorder(BorderFactory.createLineBorder(Theme.BORDURE, 1, true));
        JScrollPaneAvecBord conteneur = new JScrollPaneAvecBord(liste);
        conteneurListe.add(conteneur, BorderLayout.CENTER);
        carte.add(conteneurListe, BorderLayout.CENTER);

        // Pied
        JPanel pied = new JPanel(new BorderLayout(0, 8));
        pied.setOpaque(false);
        pied.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel aide = new JLabel("Sélectionnez une boutique puis cliquez sur « Choisir » (ou double-cliquez).");
        aide.setFont(Theme.POLICE_PETITE);
        aide.setForeground(Theme.TEXTE_SECONDAIRE);
        pied.add(aide, BorderLayout.NORTH);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutons.setOpaque(false);
        JButton boutonAnnuler = Theme.boutonSecondaire("Annuler");
        boutonAnnuler.addActionListener(e -> {
            selection = null;
            dispose();
        });
        boutonChoisir = Theme.boutonPrimaire("Choisir cette boutique");
        boutonChoisir.addActionListener(e -> valider());
        boutons.add(boutonAnnuler);
        boutons.add(boutonChoisir);
        pied.add(boutons, BorderLayout.SOUTH);
        carte.add(pied, BorderLayout.SOUTH);

        liste.addListSelectionListener(e -> mettreAJourBouton());
        liste.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && liste.getSelectedValue() != null) {
                    valider();
                }
            }
        });

        if (!boutiques.isEmpty()) {
            liste.setSelectedIndex(indexInitial);
            liste.ensureIndexIsVisible(indexInitial);
        }
        mettreAJourBouton();

        racine.add(carte, BorderLayout.CENTER);
        setContentPane(racine);
        getRootPane().setDefaultButton(boutonChoisir);
        pack();
        setLocationRelativeTo(getOwner());
        SwingUtilities.invokeLater(liste::requestFocusInWindow);
    }

    private void mettreAJourBouton() {
        if (boutonChoisir != null) {
            boutonChoisir.setEnabled(liste.getSelectedValue() != null);
        }
    }

    private void valider() {
        Boutique choisie = liste.getSelectedValue();
        if (choisie == null) {
            return;
        }
        selection = choisie;
        dispose();
    }

    /** Petit wrapper pour garder un JScrollPane standard avec une bordure fine. */
    private static final class JScrollPaneAvecBord extends javax.swing.JScrollPane {
        private static final long serialVersionUID = 1L;

        JScrollPaneAvecBord(JList<Boutique> liste) {
            super(liste);
            setBorder(BorderFactory.createEmptyBorder());
            getViewport().setBackground(Theme.SURFACE);
            getVerticalScrollBar().setUnitIncrement(16);
        }
    }

    /** Rendu d'une ligne de boutique (nom, coordonnées, badge « Active »). */
    private final class RendererBoutique extends JPanel implements ListCellRenderer<Boutique> {
        private static final long serialVersionUID = 1L;

        private final JLabel labelNom = new JLabel();
        private final JLabel labelDetails = new JLabel();
        private final JLabel badgeActif = new JLabel("Active");

        RendererBoutique() {
            setLayout(new BorderLayout(10, 0));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setOpaque(true);

            JPanel textes = new JPanel();
            textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
            textes.setOpaque(false);
            labelNom.setFont(Theme.POLICE_GRAS.deriveFont(14f));
            labelNom.setForeground(Theme.TEXTE);
            labelNom.setAlignmentX(Component.LEFT_ALIGNMENT);
            labelDetails.setFont(Theme.POLICE_PETITE);
            labelDetails.setForeground(Theme.TEXTE_SECONDAIRE);
            labelDetails.setAlignmentX(Component.LEFT_ALIGNMENT);
            textes.add(labelNom);
            textes.add(Box.createVerticalStrut(3));
            textes.add(labelDetails);
            add(textes, BorderLayout.CENTER);

            badgeActif.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
            badgeActif.setForeground(Theme.SUCCES);
            badgeActif.setBackground(Theme.SUCCES_CLAIR);
            badgeActif.setOpaque(true);
            badgeActif.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
            badgeActif.setHorizontalAlignment(SwingConstants.CENTER);
            add(badgeActif, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Boutique> list, Boutique valeur,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            setBackground(isSelected ? Theme.PRIMARY_CLAIR : Theme.SURFACE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, isSelected ? Theme.PRIMARY : Theme.SURFACE),
                    BorderFactory.createEmptyBorder(10, 10, 10, 14)));

            if (valeur != null) {
                labelNom.setText(valeur.getNom() != null ? valeur.getNom() : "Boutique sans nom");
                StringBuilder details = new StringBuilder();
                if (valeur.getAdresse() != null && !valeur.getAdresse().isBlank()) {
                    details.append(valeur.getAdresse());
                }
                if (valeur.getTelephone() != null && !valeur.getTelephone().isBlank()) {
                    if (details.length() > 0) {
                        details.append("  •  ");
                    }
                    details.append(valeur.getTelephone());
                }
                labelDetails.setText(details.length() > 0 ? details.toString() : "Aucune coordonnée renseignée");
                badgeActif.setVisible(app.Session.memeBoutique(valeur, boutiqueActive));
            } else {
                labelNom.setText("");
                labelDetails.setText("");
                badgeActif.setVisible(false);
            }
            return this;
        }
    }
}
