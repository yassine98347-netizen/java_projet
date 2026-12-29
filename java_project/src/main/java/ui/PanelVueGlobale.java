package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import app.Session;
import dao.boutiqueEntities.Boutique;
import dao.utilisateurEntities.Utilisateur;
import service.BoutiqueService;
import service.StatistiquesService;

/**
 * Vue globale du propriétaire sur l'ensemble de ses boutiques (Module 2).
 *
 * Affiche des indicateurs synthétiques et un tableau comparatif de toutes
 * les boutiques du propriétaire connecté, avec possibilité de changer de
 * boutique active.
 */
public class PanelVueGlobale extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String CARTE_TABLE = "table";
    private static final String CARTE_VIDE = "vide";

    private final BoutiqueService boutiqueService;
    private final StatistiquesService statistiquesService;
    private final Runnable actionOuvrirBoutiques;

    private final CardLayout cartes = new CardLayout();
    private final JPanel conteneurCentre = new JPanel(cartes);

    private final JLabel valeurBoutiques = new JLabel("0");
    private final JLabel detailBoutiques = new JLabel("Total gérées");
    private final JLabel valeurActive = new JLabel("Aucune");
    private final JLabel detailActive = new JLabel("Aucune sélectionnée");
    private final JLabel valeurReparateurs = new JLabel("0");
    private final JLabel valeurReparations = new JLabel("0");

    private final DefaultTableModel modeleTable;
    private final JTable table;
    private final List<Boutique> boutiques = new ArrayList<>();
    private final Map<Long, StatistiquesService.CompteursBoutique> compteurs = new HashMap<>();

    private final JButton boutonActiver;
    private final Consumer<Boutique> ecouteurBoutique;

    public PanelVueGlobale(BoutiqueService boutiqueService, Runnable actionOuvrirBoutiques) {
        this.boutiqueService = boutiqueService;
        this.statistiquesService = new StatistiquesService();
        this.actionOuvrirBoutiques = actionOuvrirBoutiques;

        this.modeleTable = new DefaultTableModel(
                new Object[]{"Boutique", "Adresse", "Téléphone", "N° patente", "Réparateurs", "Réparations", "Active"},
                0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };
        this.table = new JTable(modeleTable);
        this.boutonActiver = Theme.boutonSecondaire("Définir comme boutique active");
        this.ecouteurBoutique = b -> rafraichir();

        construireInterface();
        Session.ajouterEcouteurBoutiqueActive(ecouteurBoutique);
        rafraichir();
    }

    private void construireInterface() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // --- En-tête ---
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        JLabel titre = new JLabel("Vue globale");
        titre.setFont(Theme.POLICE_TITRE);
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sousTitre = new JLabel("Vue d'ensemble de l'activité de toutes vos boutiques.");
        sousTitre.setFont(Theme.POLICE);
        sousTitre.setForeground(Theme.TEXTE_SECONDAIRE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        titres.add(titre);
        titres.add(Box.createVerticalStrut(4));
        titres.add(sousTitre);
        entete.add(titres, BorderLayout.WEST);

        JButton boutonGerer = Theme.boutonPrimaire("Gérer mes boutiques");
        boutonGerer.addActionListener(e -> {
            if (actionOuvrirBoutiques != null) {
                actionOuvrirBoutiques.run();
            }
        });
        JPanel conteneurBouton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        conteneurBouton.setOpaque(false);
        conteneurBouton.add(boutonGerer);
        entete.add(conteneurBouton, BorderLayout.EAST);
        add(entete, BorderLayout.NORTH);

        // --- Centre : cartes + tableau ---
        JPanel centre = new JPanel(new BorderLayout(0, 14));
        centre.setOpaque(false);

        JPanel cartesIndicateurs = new JPanel(new GridLayout(1, 4, 14, 0));
        cartesIndicateurs.setOpaque(false);
        cartesIndicateurs.setPreferredSize(new Dimension(0, 108));
        cartesIndicateurs.add(creerCarte("BOUTIQUES", valeurBoutiques, detailBoutiques, Theme.PRIMARY));
        cartesIndicateurs.add(creerCarte("BOUTIQUE ACTIVE", valeurActive, detailActive, Theme.SUCCES));
        cartesIndicateurs.add(creerCarte("RÉPARATEURS", valeurReparateurs,
                new JLabel("Toutes boutiques"), new Color(0x7C3AED)));
        cartesIndicateurs.add(creerCarte("RÉPARATIONS", valeurReparations,
                new JLabel("Dossiers enregistrés"), new Color(0xD97706)));
        centre.add(cartesIndicateurs, BorderLayout.NORTH);

        // Tableau
        Theme.styliserTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(115);
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(75);

        RendererVue renderer = new RendererVue();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mettreAJourBouton();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    activerSelection();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        conteneurCentre.setBackground(Theme.SURFACE);
        conteneurCentre.add(scroll, CARTE_TABLE);
        conteneurCentre.add(creerPanneauVide(), CARTE_VIDE);

        JPanel carteTable = new JPanel(new BorderLayout());
        carteTable.setBackground(Theme.SURFACE);
        carteTable.setBorder(BorderFactory.createLineBorder(Theme.BORDURE, 1, true));
        carteTable.add(conteneurCentre, BorderLayout.CENTER);
        centre.add(carteTable, BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);

        // --- Pied ---
        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        JLabel astuce = new JLabel("Sélectionnez une boutique pour la définir comme boutique active (ou double-cliquez).");
        astuce.setFont(Theme.POLICE_PETITE);
        astuce.setForeground(Theme.TEXTE_SECONDAIRE);
        pied.add(astuce, BorderLayout.WEST);

        boutonActiver.addActionListener(e -> activerSelection());
        JPanel conteneurActiver = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        conteneurActiver.setOpaque(false);
        conteneurActiver.add(boutonActiver);
        pied.add(conteneurActiver, BorderLayout.EAST);
        add(pied, BorderLayout.SOUTH);
    }

    private JPanel creerCarte(String libelle, JLabel valeur, JLabel detail, Color couleurAccent) {
        JPanel carte = new JPanel(new BorderLayout());
        carte.setBackground(Theme.SURFACE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDURE, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setOpaque(false);

        JLabel labelLibelle = new JLabel(libelle);
        labelLibelle.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD, 11f));
        labelLibelle.setForeground(couleurAccent);
        labelLibelle.setAlignmentX(Component.LEFT_ALIGNMENT);

        valeur.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valeur.setForeground(Theme.TEXTE);
        valeur.setAlignmentX(Component.LEFT_ALIGNMENT);

        detail.setFont(Theme.POLICE_PETITE);
        detail.setForeground(Theme.TEXTE_SECONDAIRE);
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenu.add(labelLibelle);
        contenu.add(Box.createVerticalStrut(6));
        contenu.add(valeur);
        contenu.add(Box.createVerticalStrut(3));
        contenu.add(detail);
        carte.add(contenu, BorderLayout.CENTER);
        return carte;
    }

    private JPanel creerPanneauVide() {
        JPanel panneau = new JPanel();
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS));
        panneau.setBackground(Theme.SURFACE);
        panneau.setBorder(BorderFactory.createEmptyBorder(60, 30, 60, 30));

        JLabel titre = new JLabel("Vous n'avez encore aucune boutique");
        titre.setFont(Theme.POLICE_SOUS_TITRE.deriveFont(17f));
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel texte = new JLabel("Créez votre première boutique pour voir apparaître ici la vue globale de votre activité.");
        texte.setFont(Theme.POLICE);
        texte.setForeground(Theme.TEXTE_SECONDAIRE);
        texte.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton bouton = Theme.boutonPrimaire("Créer une boutique");
        bouton.setAlignmentX(Component.CENTER_ALIGNMENT);
        bouton.addActionListener(e -> {
            if (actionOuvrirBoutiques != null) {
                actionOuvrirBoutiques.run();
            }
        });

        panneau.add(titre);
        panneau.add(Box.createVerticalStrut(6));
        panneau.add(texte);
        panneau.add(Box.createVerticalStrut(16));
        panneau.add(bouton);
        return panneau;
    }

    // ---------------------------------------------------------------------
    // Données
    // ---------------------------------------------------------------------

    /** Recharge les boutiques du propriétaire et leurs compteurs. */
    public void rafraichir() {
        Utilisateur utilisateur = Session.getUtilisateur();
        if (utilisateur == null) {
            return;
        }

        Long idSelectionPrecedente = null;
        Boutique selectionPrecedente = selectionnee();
        if (selectionPrecedente != null) {
            idSelectionPrecedente = selectionPrecedente.getId();
        }

        boutiques.clear();
        boutiques.addAll(boutiqueService.listerBoutiquesDuProprietaire(utilisateur));

        compteurs.clear();
        try {
            compteurs.putAll(statistiquesService.compterPourBoutiques(boutiques));
        } catch (RuntimeException e) {
            // Les tables des autres modules peuvent ne pas encore être alimentées :
            // la vue globale reste utilisable avec des compteurs à zéro.
            compteurs.clear();
        }

        modeleTable.setRowCount(0);
        long totalReparateurs = 0;
        long totalReparations = 0;
        for (Boutique b : boutiques) {
            StatistiquesService.CompteursBoutique c = compteurs.get(b.getId());
            long nbReparateurs = c != null ? c.getNombreReparateurs() : 0;
            long nbReparations = c != null ? c.getNombreReparations() : 0;
            totalReparateurs += nbReparateurs;
            totalReparations += nbReparations;
            boolean active = Session.memeBoutique(b, Session.getBoutiqueActive());
            modeleTable.addRow(new Object[]{
                    valeurOuVide(b.getNom()),
                    valeurOuVide(b.getAdresse()),
                    valeurOuVide(b.getTelephone()),
                    valeurOuVide(b.getNumeroPatente()),
                    String.valueOf(nbReparateurs),
                    String.valueOf(nbReparations),
                    active ? "Active" : ""
            });
        }

        int total = boutiques.size();
        valeurBoutiques.setText(String.valueOf(total));
        detailBoutiques.setText(total > 1 ? "Total gérées" : "Total gérée");
        valeurReparateurs.setText(String.valueOf(totalReparateurs));
        valeurReparations.setText(String.valueOf(totalReparations));

        Boutique active = Session.getBoutiqueActive();
        if (active != null) {
            valeurActive.setText(tronquer(active.getNom() != null ? active.getNom() : "Boutique", 20));
            valeurActive.setToolTipText(active.getNom());
            String adresse = active.getAdresse();
            detailActive.setText(adresse != null && !adresse.isBlank() ? tronquer(adresse, 26) : "Boutique active");
            detailActive.setToolTipText(adresse);
        } else {
            valeurActive.setText("Aucune");
            valeurActive.setToolTipText(null);
            detailActive.setText(total == 0 ? "Créez une première boutique" : "Sélectionnez une boutique");
            detailActive.setToolTipText(null);
        }

        cartes.show(conteneurCentre, total == 0 ? CARTE_VIDE : CARTE_TABLE);

        if (idSelectionPrecedente != null) {
            selectionnerParId(idSelectionPrecedente);
        } else if (!boutiques.isEmpty()) {
            // Sélectionne la boutique active par défaut, sinon la première.
            Boutique aSelectionner = active != null ? active : boutiques.get(0);
            if (aSelectionner != null && aSelectionner.getId() != null) {
                selectionnerParId(aSelectionner.getId());
            }
        }
        mettreAJourBouton();
    }

    private void activerSelection() {
        Boutique selectionnee = selectionnee();
        if (selectionnee == null) {
            return;
        }
        if (!Session.memeBoutique(selectionnee, Session.getBoutiqueActive())) {
            Session.setBoutiqueActive(selectionnee);
        }
    }

    private void mettreAJourBouton() {
        Boutique selectionnee = selectionnee();
        boutonActiver.setEnabled(selectionnee != null
                && !Session.memeBoutique(selectionnee, Session.getBoutiqueActive()));
    }

    private Boutique selectionnee() {
        int vue = table.getSelectedRow();
        if (vue < 0) {
            return null;
        }
        int modele = table.convertRowIndexToModel(vue);
        if (modele < 0 || modele >= boutiques.size()) {
            return null;
        }
        return boutiques.get(modele);
    }

    private void selectionnerParId(Long id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < boutiques.size(); i++) {
            if (id.equals(boutiques.get(i).getId())) {
                int vue = table.convertRowIndexToView(i);
                if (vue >= 0) {
                    table.setRowSelectionInterval(vue, vue);
                    table.scrollRectToVisible(table.getCellRect(vue, 0, true));
                }
                return;
            }
        }
    }

    private static String valeurOuVide(String valeur) {
        return valeur != null ? valeur : "";
    }

    private static String tronquer(String texte, int max) {
        if (texte == null) {
            return "";
        }
        String propre = texte.trim();
        return propre.length() <= max ? propre : propre.substring(0, max - 1) + "…";
    }

    // ---------------------------------------------------------------------
    // Renderer
    // ---------------------------------------------------------------------

    private static final class RendererVue extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            label.setHorizontalAlignment(SwingConstants.LEFT);
            label.setFont(Theme.POLICE);
            if (column == 4 || column == 5) {
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(Theme.POLICE_GRAS);
            } else if (column == 6) {
                label.setHorizontalAlignment(SwingConstants.CENTER);
                String texte = value != null ? value.toString() : "";
                label.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
                if ("Active".equals(texte)) {
                    label.setText("● Active");
                    label.setForeground(Theme.SUCCES);
                } else {
                    label.setText("—");
                    label.setForeground(Theme.TEXTE_SECONDAIRE);
                }
            }
            return label;
        }
    }
}
