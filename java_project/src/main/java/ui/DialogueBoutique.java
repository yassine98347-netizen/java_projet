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
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import dao.boutiqueEntities.Boutique;
import service.BoutiqueService;

/**
 * Formulaire modal de création / modification d'une boutique (Module 2).
 *
 * En cas de validation réussie, la boutique est enregistrée via BoutiqueService
 * et getBoutique() retourne l'entité persistée (avec son id).
 */
public class DialogueBoutique extends JDialog {

    private static final long serialVersionUID = 1L;

    private final BoutiqueService boutiqueService;
    private final Boutique boutiqueExistante;

    private JTextField champNom;
    private JTextArea champAdresse;
    private JTextField champTelephone;
    private JTextField champPatente;
    private JTextArea champInformations;
    private JLabel labelErreur;
    private JButton boutonEnregistrer;

    private Boutique resultat;

    private DialogueBoutique(Window parent, Boutique boutiqueExistante) {
        super(parent, boutiqueExistante == null ? "Nouvelle boutique" : "Modifier la boutique",
                ModalityType.APPLICATION_MODAL);
        this.boutiqueService = new BoutiqueService();
        this.boutiqueExistante = boutiqueExistante;
        construireInterface();
    }

    /**
     * Ouvre le formulaire. Retourne la boutique créée / modifiée, ou null si annulé.
     */
    public static Boutique afficher(Window parent, Boutique boutique) {
        DialogueBoutique dialogue = new DialogueBoutique(parent, boutique);
        dialogue.setVisible(true);
        return dialogue.resultat;
    }

    /** Boutique créée ou modifiée après fermeture, sinon null. */
    public Boutique getBoutique() {
        return resultat;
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
        carte.setPreferredSize(new Dimension(560, 590));

        // --- En-tête ---
        JPanel entete = new JPanel();
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        entete.setOpaque(false);
        JLabel titre = new JLabel(boutiqueExistante == null ? "Nouvelle boutique" : "Modifier la boutique");
        titre.setFont(Theme.POLICE_TITRE.deriveFont(20f));
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sousTitre = new JLabel(boutiqueExistante == null
                ? "Renseignez les informations de la boutique à ajouter à votre réseau."
                : "Mettez à jour les informations de « " + boutiqueExistante.getNom() + " ».");
        sousTitre.setFont(Theme.POLICE);
        sousTitre.setForeground(Theme.TEXTE_SECONDAIRE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        entete.add(titre);
        entete.add(Box.createVerticalStrut(4));
        entete.add(sousTitre);
        entete.add(Box.createVerticalStrut(16));
        carte.add(entete, BorderLayout.NORTH);

        // --- Formulaire ---
        JPanel formulaire = new JPanel(new GridBagLayout());
        formulaire.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        champNom = Theme.champTexte();
        int ligne = 0;
        ajouterChamp(formulaire, gc, ligne++, "Nom de la boutique *", champNom);

        champAdresse = creerZoneTexte(2);
        ajouterChamp(formulaire, gc, ligne++, "Adresse", creerScroll(champAdresse, 62));

        champTelephone = Theme.champTexte();
        ajouterChamp(formulaire, gc, ligne++, "Téléphone", champTelephone);

        champPatente = Theme.champTexte();
        ajouterChamp(formulaire, gc, ligne++, "Numéro de patente", champPatente);

        champInformations = creerZoneTexte(3);
        champInformations.setToolTipText(
                "Registre de commerce, NIF, ICE, assurance, autorisations... (facultatif)");
        ajouterChamp(formulaire, gc, ligne++, "Informations administratives", creerScroll(champInformations, 80));

        if (boutiqueExistante != null) {
            champNom.setText(boutiqueExistante.getNom());
            champAdresse.setText(valeurOuVide(boutiqueExistante.getAdresse()));
            champTelephone.setText(valeurOuVide(boutiqueExistante.getTelephone()));
            champPatente.setText(valeurOuVide(boutiqueExistante.getNumeroPatente()));
            champInformations.setText(valeurOuVide(boutiqueExistante.getInformationsAdministratives()));
        }

        JScrollPane scrollFormulaire = new JScrollPane(formulaire);
        scrollFormulaire.setBorder(BorderFactory.createEmptyBorder());
        scrollFormulaire.setOpaque(false);
        scrollFormulaire.getViewport().setOpaque(false);
        scrollFormulaire.getVerticalScrollBar().setUnitIncrement(16);
        carte.add(scrollFormulaire, BorderLayout.CENTER);

        // --- Pied : erreur + boutons ---
        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        pied.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        labelErreur = new JLabel(" ");
        labelErreur.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        labelErreur.setForeground(Theme.DANGER);
        pied.add(labelErreur, BorderLayout.NORTH);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutons.setOpaque(false);
        JButton boutonAnnuler = Theme.boutonSecondaire("Annuler");
        boutonAnnuler.addActionListener(e -> {
            resultat = null;
            dispose();
        });
        boutonEnregistrer = Theme.boutonPrimaire(
                boutiqueExistante == null ? "Créer la boutique" : "Enregistrer les modifications");
        boutonEnregistrer.addActionListener(e -> enregistrer());
        boutons.add(boutonAnnuler);
        boutons.add(boutonEnregistrer);
        pied.add(boutons, BorderLayout.CENTER);
        carte.add(pied, BorderLayout.SOUTH);

        racine.add(carte, BorderLayout.CENTER);
        setContentPane(racine);

        getRootPane().setDefaultButton(boutonEnregistrer);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "annuler");
        getRootPane().getActionMap().put("annuler", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                resultat = null;
                dispose();
            }
        });

        pack();
        setLocationRelativeTo(getOwner());
        SwingUtilities.invokeLater(() -> {
            champNom.requestFocusInWindow();
            champNom.selectAll();
        });
    }

    private void ajouterChamp(JPanel panneau, GridBagConstraints gc, int numero, String libelle, JComponent champ) {
        gc.gridy = numero * 2;
        gc.insets = new Insets(numero == 0 ? 0 : 11, 0, 4, 0);
        JLabel label = new JLabel(libelle);
        label.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        label.setForeground(Theme.TEXTE);
        panneau.add(label, gc);

        gc.gridy = numero * 2 + 1;
        gc.insets = new Insets(0, 0, 0, 0);
        panneau.add(champ, gc);
    }

    private JTextArea creerZoneTexte(int lignes) {
        JTextArea zone = new JTextArea(lignes, 20);
        zone.setFont(Theme.POLICE);
        zone.setForeground(Theme.TEXTE);
        zone.setBackground(Theme.SURFACE);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        zone.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return zone;
    }

    private JScrollPane creerScroll(JTextArea zone, int hauteur) {
        JScrollPane scroll = new JScrollPane(zone);
        scroll.setPreferredSize(new Dimension(100, hauteur));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDURE, 1, true));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private static String valeurOuVide(String valeur) {
        return valeur != null ? valeur : "";
    }

    private void enregistrer() {
        Boutique saisie = new Boutique();
        if (boutiqueExistante != null) {
            saisie.setId(boutiqueExistante.getId());
        }
        saisie.setNom(champNom.getText());
        saisie.setAdresse(champAdresse.getText());
        saisie.setTelephone(champTelephone.getText());
        saisie.setNumeroPatente(champPatente.getText());
        saisie.setInformationsAdministratives(champInformations.getText());

        try {
            if (boutiqueExistante == null) {
                resultat = boutiqueService.creerBoutique(app.Session.getUtilisateur(), saisie);
            } else {
                resultat = boutiqueService.modifierBoutique(app.Session.getUtilisateur(), saisie);
            }
            dispose();
        } catch (RuntimeException e) {
            String message = e.getMessage() != null ? e.getMessage()
                    : "Erreur lors de l'enregistrement de la boutique.";
            labelErreur.setText(message);
            labelErreur.setToolTipText(message);
        }
    }
}
