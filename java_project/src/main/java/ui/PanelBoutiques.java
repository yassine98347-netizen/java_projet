package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import app.Session;
import dao.boutiqueEntities.Boutique;
import dao.utilisateurEntities.Utilisateur;
import service.BoutiqueService;

/**
 * Panneau de gestion des boutiques du propriétaire (Module 2).
 *
 * Permet de créer, modifier, lister ses boutiques et de choisir la boutique active.
 */
public class PanelBoutiques extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String CARTE_TABLE = "table";
    private static final String CARTE_VIDE = "vide";

    private final BoutiqueService boutiqueService;
    private final CardLayout cartes = new CardLayout();
    private final JPanel conteneurTable = new JPanel(cartes);
    private final DefaultTableModel modeleTable;
    private final JTable table;
    private final List<Boutique> boutiques = new ArrayList<>();
    private final JButton boutonNouvelle;
    private final JButton boutonModifier;
    private final JButton boutonActiver;
    private final JButton boutonActualiser;
    private final JLabel labelResume;
    private final Consumer<Boutique> ecouteurBoutique;

    public PanelBoutiques() {
        this(new BoutiqueService());
    }

    public PanelBoutiques(BoutiqueService boutiqueService) {
        this.boutiqueService = boutiqueService;
        this.modeleTable = new DefaultTableModel(
                new Object[]{"Nom", "Adresse", "Téléphone", "N° patente", "Informations administratives", "Active"},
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
        this.boutonNouvelle = Theme.boutonPrimaire("+  Nouvelle boutique");
        this.boutonModifier = Theme.boutonSecondaire("Modifier");
        this.boutonActiver = Theme.boutonSecondaire("Définir comme boutique active");
        this.boutonActualiser = Theme.boutonSecondaire("Actualiser");
        this.labelResume = new JLabel(" ");

        this.ecouteurBoutique = b -> {
            if (Session.getUtilisateur() != null) {
                rafraichir(null, false);
            }
        };

        construireInterface();
        Session.ajouterEcouteurBoutiqueActive(ecouteurBoutique);
        rafraichir(null, true);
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
        JLabel titre = new JLabel("Mes boutiques");
        titre.setFont(Theme.POLICE_TITRE);
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sousTitre = new JLabel("Créez, modifiez vos points de vente et choisissez la boutique active.");
        sousTitre.setFont(Theme.POLICE);
        sousTitre.setForeground(Theme.TEXTE_SECONDAIRE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        titres.add(titre);
        titres.add(Box.createVerticalStrut(4));
        titres.add(sousTitre);
        entete.add(titres, BorderLayout.WEST);

        boutonNouvelle.addActionListener(e -> nouvelleBoutique());
        JPanel conteneurBouton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        conteneurBouton.setOpaque(false);
        conteneurBouton.add(boutonNouvelle);
        entete.add(conteneurBouton, BorderLayout.EAST);
        add(entete, BorderLayout.NORTH);

        // --- Tableau ---
        Theme.styliserTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.getColumnModel().getColumn(0).setPreferredWidth(170);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);
        table.getColumnModel().getColumn(5).setPreferredWidth(75);

        RendererCellule rendererCellule = new RendererCellule();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rendererCellule);
        }
        table.getColumnModel().getColumn(4).setCellRenderer(new RendererInfos());
        table.getColumnModel().getColumn(5).setCellRenderer(new RendererActive());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mettreAJourBoutons();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    modifierBoutique();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        conteneurTable.setBackground(Theme.SURFACE);
        conteneurTable.add(scroll, CARTE_TABLE);
        conteneurTable.add(creerPanneauVide(), CARTE_VIDE);

        JPanel carteTable = new JPanel(new BorderLayout());
        carteTable.setBackground(Theme.SURFACE);
        carteTable.setBorder(BorderFactory.createLineBorder(Theme.BORDURE, 1, true));
        carteTable.add(conteneurTable, BorderLayout.CENTER);
        add(carteTable, BorderLayout.CENTER);

        // --- Pied : résumé + actions ---
        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        pied.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 0));

        JPanel textesPied = new JPanel();
        textesPied.setLayout(new BoxLayout(textesPied, BoxLayout.Y_AXIS));
        textesPied.setOpaque(false);
        labelResume.setFont(Theme.POLICE_GRAS);
        labelResume.setForeground(Theme.TEXTE);
        labelResume.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel astuce = new JLabel("Astuce : double-cliquez sur une ligne pour modifier la boutique.");
        astuce.setFont(Theme.POLICE_PETITE);
        astuce.setForeground(Theme.TEXTE_SECONDAIRE);
        astuce.setAlignmentX(Component.LEFT_ALIGNMENT);
        textesPied.add(labelResume);
        textesPied.add(Box.createVerticalStrut(3));
        textesPied.add(astuce);
        pied.add(textesPied, BorderLayout.WEST);

        boutonModifier.addActionListener(e -> modifierBoutique());
        boutonActiver.addActionListener(e -> activerBoutique());
        boutonActualiser.addActionListener(e -> rafraichir(idSelectionne(), true));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(boutonActualiser);
        actions.add(boutonModifier);
        actions.add(boutonActiver);
        pied.add(actions, BorderLayout.EAST);
        add(pied, BorderLayout.SOUTH);
    }

    private JPanel creerPanneauVide() {
        JPanel panneau = new JPanel();
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS));
        panneau.setBackground(Theme.SURFACE);
        panneau.setBorder(BorderFactory.createEmptyBorder(60, 30, 60, 30));

        JLabel titre = new JLabel("Aucune boutique pour le moment");
        titre.setFont(Theme.POLICE_SOUS_TITRE.deriveFont(17f));
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel texte = new JLabel("Créez votre première boutique pour commencer à gérer votre activité.");
        texte.setFont(Theme.POLICE);
        texte.setForeground(Theme.TEXTE_SECONDAIRE);
        texte.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton boutonCreer = Theme.boutonPrimaire("Créer ma première boutique");
        boutonCreer.setAlignmentX(Component.CENTER_ALIGNMENT);
        boutonCreer.addActionListener(e -> nouvelleBoutique());

        panneau.add(titre);
        panneau.add(Box.createVerticalStrut(6));
        panneau.add(texte);
        panneau.add(Box.createVerticalStrut(18));
        panneau.add(boutonCreer);
        return panneau;
    }

    // ---------------------------------------------------------------------
    // Actions
    // ---------------------------------------------------------------------

    /** Ouvre le formulaire de création d'une boutique. */
    public void nouvelleBoutique() {
        Window parent = SwingUtilities.getWindowAncestor(this);
        Boutique creee = DialogueBoutique.afficher(parent, null);
        if (creee == null) {
            return;
        }
        // La première boutique créée devient automatiquement la boutique active.
        if (Session.getBoutiqueActive() == null) {
            Session.setBoutiqueActive(creee);
        }
        rafraichir(creee.getId(), true);
    }

    private void modifierBoutique() {
        Boutique selectionnee = selectionnee();
        if (selectionnee == null) {
            return;
        }
        Window parent = SwingUtilities.getWindowAncestor(this);
        Boutique modifiee = DialogueBoutique.afficher(parent, selectionnee);
        if (modifiee == null) {
            return;
        }
        if (Session.memeBoutique(selectionnee, Session.getBoutiqueActive())) {
            // Met à jour l'objet actif (nom, adresse...) et prévient tous les panneaux.
            Session.setBoutiqueActive(modifiee);
        }
        rafraichir(modifiee.getId(), true);
    }

    private void activerBoutique() {
        Boutique selectionnee = selectionnee();
        if (selectionnee == null) {
            return;
        }
        Session.setBoutiqueActive(selectionnee);
        mettreAJourBoutons();
    }

    /**
     * Recharge la liste depuis la base. Si rafraichirDepuisBase est false, seul
     * l'affichage de la colonne « Active » est actualisé (changement de boutique active).
     */
    private void rafraichir(Long idASelectionner, boolean depuisBase) {
        Utilisateur utilisateur = Session.getUtilisateur();
        if (utilisateur == null) {
            return;
        }
        if (!depuisBase && boutiques.size() == modeleTable.getRowCount() && !boutiques.isEmpty()) {
            for (int i = 0; i < boutiques.size(); i++) {
                boolean active = Session.memeBoutique(boutiques.get(i), Session.getBoutiqueActive());
                modeleTable.setValueAt(active ? "Active" : "", i, 5);
            }
            mettreAJourBoutons();
            return;
        }

        boutiques.clear();
        modeleTable.setRowCount(0);
        boutiques.addAll(boutiqueService.listerBoutiquesDuProprietaire(utilisateur));
        for (Boutique b : boutiques) {
            boolean active = Session.memeBoutique(b, Session.getBoutiqueActive());
            modeleTable.addRow(new Object[]{
                    valeurOuVide(b.getNom()),
                    valeurOuVide(b.getAdresse()),
                    valeurOuVide(b.getTelephone()),
                    valeurOuVide(b.getNumeroPatente()),
                    valeurOuVide(b.getInformationsAdministratives()),
                    active ? "Active" : ""
            });
        }

        int total = boutiques.size();
        labelResume.setText(total == 0 ? "Aucune boutique"
                : total + (total > 1 ? " boutiques" : " boutique"));

        cartes.show(conteneurTable, total == 0 ? CARTE_VIDE : CARTE_TABLE);
        if (idASelectionner != null) {
            selectionnerParId(idASelectionner);
        }
        mettreAJourBoutons();
        recalculerLargeursColonnes();
    }

    private void recalculerLargeursColonnes() {
        // Laisse les colonnes s'adapter à la largeur disponible sans écraser les proportions.
        table.getColumnModel().getColumn(0).setPreferredWidth(170);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);
        table.getColumnModel().getColumn(5).setPreferredWidth(75);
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

    private void mettreAJourBoutons() {
        Boutique selectionnee = selectionnee();
        boolean aSelection = selectionnee != null;
        boutonModifier.setEnabled(aSelection);
        boutonActiver.setEnabled(aSelection && !Session.memeBoutique(selectionnee, Session.getBoutiqueActive()));
        boutonActualiser.setEnabled(Session.getUtilisateur() != null);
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

    private Long idSelectionne() {
        Boutique selectionnee = selectionnee();
        return selectionnee != null ? selectionnee.getId() : null;
    }

    private static String valeurOuVide(String valeur) {
        return valeur != null ? valeur : "";
    }

    // ---------------------------------------------------------------------
    // Renderers
    // ---------------------------------------------------------------------

    private static final class RendererCellule extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        RendererCellule() {
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return c;
        }
    }

    private static final class RendererInfos extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        RendererInfos() {
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            String texte = value != null ? value.toString() : "";
            // Affiche le début sur une ligne, le texte complet en infobulle.
            String court = texte.replace('\n', ' ');
            if (court.length() > 42) {
                court = court.substring(0, 42) + "…";
            }
            label.setText(court);
            label.setToolTipText(texte.isEmpty() ? null : texte);
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return label;
        }
    }

    private static final class RendererActive extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        RendererActive() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            if ("Active".equals(value)) {
                label.setText("● Active");
                label.setForeground(Theme.SUCCES);
            } else {
                label.setText("—");
                label.setForeground(Theme.TEXTE_SECONDAIRE);
            }
            label.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            return label;
        }
    }
}
