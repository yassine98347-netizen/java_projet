package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

import app.Main;
import app.Session;
import dao.boutiqueEntities.Boutique;
import dao.db.Database;
import dao.utilisateurEntities.Role;
import dao.utilisateurEntities.Utilisateur;
import service.BoutiqueService;

/**
 * Fenêtre principale de l'application (Module 2).
 *
 * - Affiche les onglets selon le rôle de l'utilisateur connecté :
 *      PROPRIETAIRE : « Vue globale », « Boutiques »
 *      REPARATEUR   : « Mon espace »
 * - Expose une API d'extension pour que les autres modules ajoutent leurs onglets :
 *      fenetre.ajouterOnglet("Réparations", panelReparations);
 *      fenetre.ajouterOnglet("Caisse", panelCaisse, Role.PROPRIETAIRE, Role.REPARATEUR);
 *      fenetre.ajouterOngletProprietaire(...) / ajouterOngletReparateur(...)
 * - Permet au propriétaire de changer la boutique active (SelecteurBoutique).
 */
public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    private final BoutiqueService boutiqueService;

    private JTabbedPane onglets;
    private JLabel labelUtilisateur;
    private JLabel labelRole;
    private JLabel labelBoutiqueActive;
    private JButton boutonChangerBoutique;

    private PanelBoutiques panelBoutiques;
    private PanelVueGlobale panelVueGlobale;
    private JPanel panneauMonEspace;

    private final Consumer<Boutique> ecouteurBoutique = b -> rafraichirEntete();

    public FenetrePrincipale() {
        this(new BoutiqueService());
    }

    public FenetrePrincipale(BoutiqueService boutiqueService) {
        if (Session.getUtilisateur() == null) {
            throw new IllegalStateException("Impossible d'ouvrir la fenêtre principale sans session.");
        }
        this.boutiqueService = boutiqueService;

        setTitle("Gestion Réparation");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 640));
        setSize(1180, 740);
        setLocationRelativeTo(null);

        construireInterface();
        construireMenu();

        Session.ajouterEcouteurBoutiqueActive(ecouteurBoutique);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quitter();
            }
        });

        rafraichirEntete();
    }

    // ---------------------------------------------------------------------
    // Construction de l'interface
    // ---------------------------------------------------------------------

    private void construireInterface() {
        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(Theme.FOND);
        setContentPane(racine);

        racine.add(creerEntete(), BorderLayout.NORTH);
        racine.add(creerOnglets(), BorderLayout.CENTER);
        racine.add(creerBarreStatut(), BorderLayout.SOUTH);
    }

    private JPanel creerEntete() {
        JPanel entete = new JPanel(new BorderLayout(16, 0));
        entete.setBackground(Theme.SURFACE);
        entete.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDURE),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        // Marque à gauche
        JPanel marque = new JPanel();
        marque.setLayout(new BoxLayout(marque, BoxLayout.Y_AXIS));
        marque.setOpaque(false);
        JLabel titre = new JLabel("Gestion Réparation");
        titre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titre.setForeground(Theme.PRIMARY_FONCE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sousTitre = new JLabel("Boutiques & infrastructure");
        sousTitre.setFont(Theme.POLICE_PETITE);
        sousTitre.setForeground(Theme.TEXTE_SECONDAIRE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        marque.add(titre);
        marque.add(Box.createVerticalStrut(2));
        marque.add(sousTitre);
        entete.add(marque, BorderLayout.WEST);

        // Infos session à droite
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        droite.setOpaque(false);

        labelBoutiqueActive = new JLabel("Aucune boutique active");
        labelBoutiqueActive.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        labelBoutiqueActive.setOpaque(true);
        labelBoutiqueActive.setBorder(BorderFactory.createEmptyBorder(6, 11, 6, 11));
        droite.add(labelBoutiqueActive);

        boutonChangerBoutique = Theme.boutonSecondaire("Changer de boutique");
        boutonChangerBoutique.addActionListener(e -> changerBoutiqueActive());
        droite.add(boutonChangerBoutique);

        JPanel infosUtilisateur = new JPanel();
        infosUtilisateur.setLayout(new BoxLayout(infosUtilisateur, BoxLayout.Y_AXIS));
        infosUtilisateur.setOpaque(false);
        labelUtilisateur = new JLabel("Utilisateur");
        labelUtilisateur.setFont(Theme.POLICE_GRAS);
        labelUtilisateur.setForeground(Theme.TEXTE);
        labelUtilisateur.setAlignmentX(Component.RIGHT_ALIGNMENT);
        labelRole = new JLabel(" ");
        labelRole.setFont(Theme.POLICE_PETITE);
        labelRole.setForeground(Theme.TEXTE_SECONDAIRE);
        labelRole.setAlignmentX(Component.RIGHT_ALIGNMENT);
        infosUtilisateur.add(labelUtilisateur);
        infosUtilisateur.add(Box.createVerticalStrut(1));
        infosUtilisateur.add(labelRole);
        droite.add(infosUtilisateur);

        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    private JTabbedPane creerOnglets() {
        onglets = new JTabbedPane();
        onglets.setFont(Theme.POLICE_GRAS);
        onglets.setBackground(Theme.FOND);
        onglets.setForeground(Theme.TEXTE);
        onglets.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));

        Utilisateur utilisateur = Session.getUtilisateur();
        if (utilisateur.getRole() == Role.PROPRIETAIRE) {
            panelVueGlobale = new PanelVueGlobale(boutiqueService, () -> selectionnerOnglet("Boutiques"));
            onglets.addTab("Vue globale", panelVueGlobale);

            panelBoutiques = new PanelBoutiques(boutiqueService);
            onglets.addTab("Boutiques", panelBoutiques);

            // S'il n'y a encore aucune boutique, on ouvre directement l'onglet de création.
            if (boutiqueService.listerBoutiquesDuProprietaire(utilisateur).isEmpty()) {
                onglets.setSelectedIndex(1);
            }
        } else {
            panneauMonEspace = creerPanneauMonEspace();
            onglets.addTab("Mon espace", panneauMonEspace);
        }
        return onglets;
    }

    /**
     * Contenu par défaut pour un réparateur : sa boutique de rattachement.
     * Les modules Réparations / Caisse ajouteront leurs propres onglets via ajouterOnglet(...).
     */
    private JPanel creerPanneauMonEspace() {
        JPanel panneau = new JPanel(new BorderLayout(0, 14));
        panneau.setBackground(Theme.FOND);
        panneau.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        Utilisateur utilisateur = Session.getUtilisateur();
        JPanel entete = new JPanel();
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        entete.setOpaque(false);
        JLabel titre = new JLabel("Bonjour, " + prenomOuLogin(utilisateur));
        titre.setFont(Theme.POLICE_TITRE);
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sousTitre = new JLabel("Vous êtes connecté en tant que réparateur sur votre espace de travail.");
        sousTitre.setFont(Theme.POLICE);
        sousTitre.setForeground(Theme.TEXTE_SECONDAIRE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        entete.add(titre);
        entete.add(Box.createVerticalStrut(4));
        entete.add(sousTitre);
        panneau.add(entete, BorderLayout.NORTH);

        JPanel carte = new JPanel(new GridBagLayout());
        carte.setBackground(Theme.SURFACE);
        carte.setBorder(Theme.bordureCarte());

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, 12, 0);

        JLabel titreCarte = new JLabel("Ma boutique");
        titreCarte.setFont(Theme.POLICE_SOUS_TITRE.deriveFont(17f));
        titreCarte.setForeground(Theme.TEXTE);
        gc.gridwidth = 2;
        carte.add(titreCarte, gc);

        Boutique boutique = Session.getBoutiqueActive();
        if (boutique == null) {
            gc.gridy++;
            gc.gridwidth = 2;
            gc.insets = new Insets(0, 0, 0, 0);
            JLabel message = new JLabel("<html>Aucune boutique n'est associée à votre compte pour le moment.<br>"
                    + "Contactez votre propriétaire pour être rattaché à une boutique.</html>");
            message.setFont(Theme.POLICE);
            message.setForeground(Theme.AVERTISSEMENT);
            carte.add(message, gc);
        } else {
            int ligne = 1;
            ajouterLigneInfo(carte, gc, ligne++, "Nom", boutique.getNom());
            ajouterLigneInfo(carte, gc, ligne++, "Adresse", boutique.getAdresse());
            ajouterLigneInfo(carte, gc, ligne++, "Téléphone", boutique.getTelephone());
            ajouterLigneInfo(carte, gc, ligne++, "N° de patente", boutique.getNumeroPatente());
            ajouterLigneInfo(carte, gc, ligne++, "Informations administratives", boutique.getInformationsAdministratives());
            ajouterLigneInfo(carte, gc, ligne++, "Date de création", boutique.getDateCreation() != null
                    ? boutique.getDateCreation().toLocalDate().toString() : null);
        }
        panneau.add(carte, BorderLayout.CENTER);

        JPanel info = new JPanel(new BorderLayout());
        info.setBackground(Theme.PRIMARY_CLAIR);
        info.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel texteInfo = new JLabel("Les onglets Réparations et Caisse ajoutés par les autres modules apparaîtront ici.");
        texteInfo.setFont(Theme.POLICE_PETITE);
        texteInfo.setForeground(Theme.PRIMARY_FONCE);
        info.add(texteInfo, BorderLayout.WEST);
        panneau.add(info, BorderLayout.SOUTH);

        return panneau;
    }

    private void ajouterLigneInfo(JPanel panneau, GridBagConstraints gc, int ligne, String libelle, String valeur) {
        gc.gridwidth = 1;
        gc.gridy = ligne;
        gc.gridx = 0;
        gc.insets = new Insets(6, 0, 6, 24);
        JLabel label = new JLabel(libelle);
        label.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        label.setForeground(Theme.TEXTE_SECONDAIRE);
        panneau.add(label, gc);

        gc.gridx = 1;
        gc.insets = new Insets(6, 0, 6, 0);
        String affiche = (valeur != null && !valeur.isBlank()) ? valeur : "—";
        JLabel valeurLabel = new JLabel(affiche.replace("\n", " "));
        valeurLabel.setFont(Theme.POLICE);
        valeurLabel.setForeground(Theme.TEXTE);
        panneau.add(valeurLabel, gc);
    }

    private JPanel creerBarreStatut() {
        JPanel barre = new JPanel(new BorderLayout());
        barre.setBackground(Theme.SURFACE);
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDURE),
                BorderFactory.createEmptyBorder(7, 20, 7, 20)));

        JLabel etatBase = new JLabel("● Base de données connectée  •  MySQL / reparation");
        etatBase.setFont(Theme.POLICE_PETITE);
        etatBase.setForeground(Theme.SUCCES);
        barre.add(etatBase, BorderLayout.WEST);

        JLabel version = new JLabel("Module 2 — Boutiques & infrastructure");
        version.setFont(Theme.POLICE_PETITE);
        version.setForeground(Theme.TEXTE_SECONDAIRE);
        barre.add(version, BorderLayout.EAST);
        return barre;
    }

    private void construireMenu() {
        JMenuBar barreMenu = new JMenuBar();

        JMenu menuFichier = new JMenu("Fichier");
        if (Session.estProprietaire()) {
            JMenuItem itemChanger = new JMenuItem("Changer de boutique active...");
            itemChanger.addActionListener(e -> changerBoutiqueActive());
            menuFichier.add(itemChanger);
            menuFichier.addSeparator();
        }
        JMenuItem itemDeconnexion = new JMenuItem("Se déconnecter");
        itemDeconnexion.addActionListener(e -> seDeconnecter());
        menuFichier.add(itemDeconnexion);

        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemQuitter.addActionListener(e -> quitter());
        menuFichier.add(itemQuitter);
        barreMenu.add(menuFichier);

        if (Session.estProprietaire()) {
            JMenu menuBoutiques = new JMenu("Boutiques");
            JMenuItem itemNouvelle = new JMenuItem("Nouvelle boutique...");
            itemNouvelle.addActionListener(e -> {
                selectionnerOnglet("Boutiques");
                if (panelBoutiques != null) {
                    panelBoutiques.nouvelleBoutique();
                }
            });
            menuBoutiques.add(itemNouvelle);

            JMenuItem itemGerer = new JMenuItem("Gérer mes boutiques");
            itemGerer.addActionListener(e -> selectionnerOnglet("Boutiques"));
            menuBoutiques.add(itemGerer);

            JMenuItem itemVue = new JMenuItem("Vue globale");
            itemVue.addActionListener(e -> selectionnerOnglet("Vue globale"));
            menuBoutiques.add(itemVue);
            barreMenu.add(menuBoutiques);
        }

        JMenu menuAide = new JMenu("Aide");
        JMenuItem itemAPropos = new JMenuItem("À propos");
        itemAPropos.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "<html><b>Gestion Réparation — Module 2</b><br>"
                        + "Boutiques & infrastructure<br><br>"
                        + "• Gestion des boutiques du propriétaire<br>"
                        + "• Choix de la boutique active<br>"
                        + "• Vue globale de toutes les boutiques<br>"
                        + "• Connexion MySQL, session et fenêtre principale</html>",
                "À propos", JOptionPane.INFORMATION_MESSAGE));
        menuAide.add(itemAPropos);
        barreMenu.add(menuAide);

        setJMenuBar(barreMenu);
    }

    // ---------------------------------------------------------------------
    // Session / boutique active
    // ---------------------------------------------------------------------

    private void rafraichirEntete() {
        Utilisateur utilisateur = Session.getUtilisateur();
        if (utilisateur == null) {
            return;
        }
        labelUtilisateur.setText(nomComplet(utilisateur));
        if (utilisateur.getRole() == Role.PROPRIETAIRE) {
            labelRole.setText("Propriétaire");
        } else if (utilisateur.getRole() == Role.REPARATEUR) {
            labelRole.setText("Réparateur");
        } else {
            labelRole.setText("Utilisateur");
        }

        Boutique active = Session.getBoutiqueActive();
        if (active != null) {
            labelBoutiqueActive.setText("Boutique active : " + active.getNom());
            labelBoutiqueActive.setBackground(Theme.SUCCES_CLAIR);
            labelBoutiqueActive.setForeground(Theme.SUCCES);
            String infos = active.getAdresse() != null ? active.getNom() + " — " + active.getAdresse() : active.getNom();
            labelBoutiqueActive.setToolTipText(infos);
        } else {
            labelBoutiqueActive.setText("Aucune boutique active");
            labelBoutiqueActive.setBackground(Theme.AVERTISSEMENT_CLAIR);
            labelBoutiqueActive.setForeground(Theme.AVERTISSEMENT);
            labelBoutiqueActive.setToolTipText("Créez ou choisissez une boutique pour travailler sur un périmètre précis.");
        }

        if (boutonChangerBoutique != null) {
            boutonChangerBoutique.setVisible(Session.estProprietaire());
        }
    }

    /**
     * Permet au propriétaire de choisir une autre boutique active parmi les siennes.
     */
    public void changerBoutiqueActive() {
        if (!Session.estProprietaire()) {
            return;
        }
        Utilisateur utilisateur = Session.getUtilisateur();
        if (utilisateur == null) {
            return;
        }
        List<Boutique> boutiques = boutiqueService.listerBoutiquesDuProprietaire(utilisateur);
        if (boutiques.isEmpty()) {
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Vous n'avez encore aucune boutique.\nVoulez-vous en créer une maintenant ?",
                    "Aucune boutique", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (reponse == JOptionPane.YES_OPTION) {
                selectionnerOnglet("Boutiques");
                if (panelBoutiques != null) {
                    panelBoutiques.nouvelleBoutique();
                }
            }
            return;
        }
        Boutique choix = SelecteurBoutique.choisir(this, boutiques, Session.getBoutiqueActive());
        if (choix != null) {
            Session.setBoutiqueActive(choix);
        }
    }

    /**
     * Appelée au premier lancement d'un propriétaire sans boutique : propose
     * directement de créer sa première boutique.
     */
    public void proposerCreationPremiereBoutique() {
        if (!Session.estProprietaire() || panelBoutiques == null) {
            return;
        }
        Utilisateur utilisateur = Session.getUtilisateur();
        if (utilisateur == null) {
            return;
        }
        if (!boutiqueService.listerBoutiquesDuProprietaire(utilisateur).isEmpty()) {
            return;
        }
        selectionnerOnglet("Boutiques");
        int reponse = JOptionPane.showConfirmDialog(this,
                "Bienvenue " + prenomOuLogin(utilisateur) + " !\n\n"
                        + "Vous n'avez encore aucune boutique.\n"
                        + "Voulez-vous créer votre première boutique maintenant ?",
                "Première boutique", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (reponse == JOptionPane.YES_OPTION) {
            panelBoutiques.nouvelleBoutique();
        }
    }

    // ---------------------------------------------------------------------
    // API d'extension pour les autres modules
    // ---------------------------------------------------------------------

    /** Ajoute un onglet visible par tous les rôles. */
    public void ajouterOnglet(String titre, Component contenu) {
        if (titre == null || titre.isBlank() || contenu == null) {
            throw new IllegalArgumentException("Le titre et le contenu de l'onglet sont obligatoires.");
        }
        onglets.addTab(titre, contenu);
    }

    /**
     * Ajoute un onglet uniquement si le rôle de l'utilisateur connecté fait partie
     * des rôles autorisés.
     */
    public void ajouterOnglet(String titre, Component contenu, Role... rolesAutorises) {
        if (rolesAutorises == null || rolesAutorises.length == 0) {
            ajouterOnglet(titre, contenu);
            return;
        }
        Role roleCourant = Session.getRole();
        for (Role role : rolesAutorises) {
            if (role == roleCourant) {
                ajouterOnglet(titre, contenu);
                return;
            }
        }
    }

    public void ajouterOngletProprietaire(String titre, Component contenu) {
        ajouterOnglet(titre, contenu, Role.PROPRIETAIRE);
    }

    public void ajouterOngletReparateur(String titre, Component contenu) {
        ajouterOnglet(titre, contenu, Role.REPARATEUR);
    }

    /** Retire un onglet précédemment ajouté. */
    public void retirerOnglet(Component contenu) {
        if (contenu != null) {
            onglets.remove(contenu);
        }
    }

    /** Sélectionne un onglet par son titre (ne fait rien s'il est introuvable). */
    public void selectionnerOnglet(String titre) {
        if (titre == null) {
            return;
        }
        for (int i = 0; i < onglets.getTabCount(); i++) {
            if (titre.equals(onglets.getTitleAt(i))) {
                onglets.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Accès au JTabbedPane pour les modules qui veulent personnaliser leurs onglets. */
    public JTabbedPane getOnglets() {
        return onglets;
    }

    public PanelBoutiques getPanelBoutiques() {
        return panelBoutiques;
    }

    public PanelVueGlobale getPanelVueGlobale() {
        return panelVueGlobale;
    }

    // ---------------------------------------------------------------------
    // Déconnexion / fermeture
    // ---------------------------------------------------------------------

    private void seDeconnecter() {
        int reponse = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment vous déconnecter ?",
                "Déconnexion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (reponse != JOptionPane.YES_OPTION) {
            return;
        }
        Session.fermer();
        dispose();
        SwingUtilities.invokeLater(Main::lancer);
    }

    private void quitter() {
        int reponse = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment quitter l'application ?",
                "Quitter", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (reponse != JOptionPane.YES_OPTION) {
            return;
        }
        Session.fermer();
        Database.fermer();
        dispose();
        System.exit(0);
    }

    // ---------------------------------------------------------------------
    // Utilitaires d'affichage
    // ---------------------------------------------------------------------

    private static String nomComplet(Utilisateur utilisateur) {
        String prenom = utilisateur.getPrenom() != null ? utilisateur.getPrenom().trim() : "";
        String nom = utilisateur.getNom() != null ? utilisateur.getNom().trim() : "";
        String complet = (prenom + " " + nom).trim();
        if (!complet.isEmpty()) {
            return complet;
        }
        return utilisateur.getLogin() != null ? utilisateur.getLogin() : "Utilisateur";
    }

    private static String prenomOuLogin(Utilisateur utilisateur) {
        if (utilisateur == null) {
            return "";
        }
        if (utilisateur.getPrenom() != null && !utilisateur.getPrenom().isBlank()) {
            return utilisateur.getPrenom().trim();
        }
        return utilisateur.getLogin() != null ? utilisateur.getLogin() : "";
    }
}
