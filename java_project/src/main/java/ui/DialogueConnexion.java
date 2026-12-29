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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import dao.db.Database;
import dao.utilisateurEntities.Role;
import dao.utilisateurEntities.Utilisateur;

/**
 * Écran de connexion autonome du Module 2.
 *
 * Il vérifie les identifiants par SHA-256 (même convention que le Module 1)
 * et crée automatiquement le premier compte PROPRIETAIRE lorsque la table
 * utilisateur est vide, afin que l'application soit utilisable dès le premier
 * lancement. Quand le Module 1 fournira son propre écran/AuthService, il suffira
 * de remplacer l'appel dans Main par son authentification puis Session.ouvrir(...).
 */
public class DialogueConnexion extends JDialog {

    private static final long serialVersionUID = 1L;

    private final boolean premierDemarrage;

    private JTextField champLogin;
    private JPasswordField champMotDePasse;

    private JTextField champNom;
    private JTextField champPrenom;
    private JTextField champTelephone;
    private JTextField champLoginCreation;
    private JPasswordField champMotDePasseCreation;
    private JPasswordField champConfirmation;

    private JLabel labelErreur;
    private JButton boutonValider;
    private Utilisateur resultat;

    private DialogueConnexion(Window parent) {
        super(parent, "Connexion", ModalityType.APPLICATION_MODAL);
        this.premierDemarrage = compterUtilisateurs() == 0;
        construireInterface();
    }

    /**
     * Affiche le dialogue de connexion (ou de création du premier propriétaire)
     * et retourne l'utilisateur authentifié, ou null si l'utilisateur annule.
     */
    public static Utilisateur afficher(Window parent) {
        DialogueConnexion dialogue = new DialogueConnexion(parent);
        dialogue.setVisible(true);
        return dialogue.resultat;
    }

    private void construireInterface() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(Theme.FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(Theme.SURFACE);
        carte.setBorder(Theme.bordureCarte());
        carte.setPreferredSize(new Dimension(450, premierDemarrage ? 540 : 370));

        JLabel marque = new JLabel("Gestion Réparation");
        marque.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD, 12f));
        marque.setForeground(Theme.PRIMARY);
        marque.setAlignmentX(Component.LEFT_ALIGNMENT);
        carte.add(marque);
        carte.add(Box.createVerticalStrut(6));

        JLabel titre = new JLabel(premierDemarrage ? "Bienvenue !" : "Connexion à votre espace");
        titre.setFont(Theme.POLICE_TITRE);
        titre.setForeground(Theme.TEXTE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        carte.add(titre);
        carte.add(Box.createVerticalStrut(4));

        JLabel sousTitre = new JLabel(premierDemarrage
                ? "<html>Premier lancement : créez le compte propriétaire<br>pour commencer à gérer vos boutiques.</html>"
                : "<html>Connectez-vous pour retrouver vos boutiques et<br>votre espace de travail.</html>");
        sousTitre.setFont(Theme.POLICE);
        sousTitre.setForeground(Theme.TEXTE_SECONDAIRE);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        carte.add(sousTitre);
        carte.add(Box.createVerticalStrut(18));

        JPanel formulaire = new JPanel(new GridBagLayout());
        formulaire.setOpaque(false);
        formulaire.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (premierDemarrage) {
            construireFormulaireCreation(formulaire);
        } else {
            construireFormulaireConnexion(formulaire);
        }
        carte.add(formulaire);

        labelErreur = new JLabel(" ");
        labelErreur.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        labelErreur.setForeground(Theme.DANGER);
        labelErreur.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelErreur.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
        carte.add(labelErreur);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JButton boutonQuitter = Theme.boutonSecondaire("Quitter");
        boutonQuitter.addActionListener(e -> {
            resultat = null;
            dispose();
        });

        boutonValider = Theme.boutonPrimaire(premierDemarrage ? "Créer le compte propriétaire" : "Se connecter");
        boutonValider.addActionListener(e -> {
            if (premierDemarrage) {
                validerCreationProprietaire();
            } else {
                validerConnexion();
            }
        });

        JPanel boutonsDroite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutonsDroite.setOpaque(false);
        boutonsDroite.add(boutonQuitter);
        boutonsDroite.add(boutonValider);
        actions.add(boutonsDroite, BorderLayout.EAST);
        carte.add(actions);

        if (premierDemarrage) {
            carte.add(Box.createVerticalStrut(10));
            JLabel note = new JLabel("<html><i>Ce compte est le propriétaire principal : il pourra créer ses boutiques, "
                    + "puis ses réparateurs.</i></html>");
            note.setFont(Theme.POLICE_PETITE);
            note.setForeground(Theme.TEXTE_SECONDAIRE);
            note.setAlignmentX(Component.LEFT_ALIGNMENT);
            carte.add(note);
        }

        racine.add(carte, BorderLayout.CENTER);
        setContentPane(racine);

        getRootPane().setDefaultButton(boutonValider);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fermer");
        getRootPane().getActionMap().put("fermer", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                resultat = null;
                dispose();
            }
        });

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void construireFormulaireConnexion(JPanel formulaire) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;

        champLogin = Theme.champTexte();
        champLogin.setPreferredSize(new Dimension(360, 36));
        ajouterChamp(formulaire, gc, 0, "Identifiant", champLogin);

        champMotDePasse = new JPasswordField();
        styliserMotDePasse(champMotDePasse);
        ajouterChamp(formulaire, gc, 1, "Mot de passe", champMotDePasse);

        SwingUtilities.invokeLater(champLogin::requestFocusInWindow);
    }

    private void construireFormulaireCreation(JPanel formulaire) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;

        champPrenom = Theme.champTexte();
        champNom = Theme.champTexte();
        champTelephone = Theme.champTexte();
        champLoginCreation = Theme.champTexte();
        champMotDePasseCreation = new JPasswordField();
        styliserMotDePasse(champMotDePasseCreation);
        champConfirmation = new JPasswordField();
        styliserMotDePasse(champConfirmation);

        JPanel ligneNom = new JPanel(new GridBagLayout());
        ligneNom.setOpaque(false);
        GridBagConstraints gc2 = new GridBagConstraints();
        gc2.gridx = 0;
        gc2.gridy = 0;
        gc2.weightx = 1;
        gc2.fill = GridBagConstraints.HORIZONTAL;
        gc2.insets = new Insets(0, 0, 4, 10);
        JLabel labelPrenom = new JLabel("Prénom");
        labelPrenom.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        labelPrenom.setForeground(Theme.TEXTE);
        ligneNom.add(labelPrenom, gc2);
        gc2.gridx = 1;
        gc2.insets = new Insets(0, 0, 4, 0);
        JLabel labelNom = new JLabel("Nom");
        labelNom.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        labelNom.setForeground(Theme.TEXTE);
        ligneNom.add(labelNom, gc2);
        gc2.gridy = 1;
        gc2.fill = GridBagConstraints.HORIZONTAL;
        gc2.insets = new Insets(0, 0, 0, 10);
        ligneNom.add(champPrenom, gc2);
        gc2.gridx = 1;
        gc2.insets = new Insets(0, 0, 0, 0);
        ligneNom.add(champNom, gc2);

        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 10, 0);
        formulaire.add(ligneNom, gc);
        ajouterChamp(formulaire, gc, 1, "Téléphone (optionnel)", champTelephone);
        ajouterChamp(formulaire, gc, 2, "Identifiant de connexion", champLoginCreation);
        ajouterChamp(formulaire, gc, 3, "Mot de passe (4 caractères minimum)", champMotDePasseCreation);
        ajouterChamp(formulaire, gc, 4, "Confirmer le mot de passe", champConfirmation);

        SwingUtilities.invokeLater(champPrenom::requestFocusInWindow);
    }

    private void ajouterChamp(JPanel panneau, GridBagConstraints gc, int numero, String libelle, JComponent champ) {
        gc.gridy = numero * 2;
        gc.insets = new Insets(numero == 0 ? 0 : 10, 0, 4, 0);
        JLabel label = new JLabel(libelle);
        label.setFont(Theme.POLICE_PETITE.deriveFont(Font.BOLD));
        label.setForeground(Theme.TEXTE);
        panneau.add(label, gc);

        gc.gridy = numero * 2 + 1;
        gc.insets = new Insets(0, 0, 0, 0);
        panneau.add(champ, gc);
    }

    private void styliserMotDePasse(JPasswordField champ) {
        champ.setFont(Theme.POLICE);
        champ.setForeground(Theme.TEXTE);
        champ.setBackground(Theme.SURFACE);
        champ.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDURE, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        champ.setPreferredSize(new Dimension(360, 36));
    }

    private void afficherErreur(String message) {
        labelErreur.setText(message != null && !message.isBlank() ? message : " ");
    }

    // ---------------------------------------------------------------------
    // Authentification
    // ---------------------------------------------------------------------

    private void validerConnexion() {
        String login = champLogin.getText() != null ? champLogin.getText().trim() : "";
        String motDePasse = new String(champMotDePasse.getPassword());

        if (login.isEmpty() || motDePasse.isEmpty()) {
            afficherErreur("Veuillez saisir votre identifiant et votre mot de passe.");
            return;
        }

        try {
            Utilisateur utilisateur = trouverParLogin(login);
            String empreinte = hacherMotDePasse(motDePasse);
            if (utilisateur == null || utilisateur.getMotDePasse() == null
                    || !empreinte.equalsIgnoreCase(utilisateur.getMotDePasse().trim())) {
                afficherErreur("Identifiant ou mot de passe incorrect.");
                champMotDePasse.selectAll();
                champMotDePasse.requestFocusInWindow();
                return;
            }
            resultat = utilisateur;
            dispose();
        } catch (RuntimeException e) {
            afficherErreur("Erreur lors de la connexion : " + messageLisible(e));
        }
    }

    private void validerCreationProprietaire() {
        String prenom = texte(champPrenom);
        String nom = texte(champNom);
        String telephone = texte(champTelephone);
        String login = texte(champLoginCreation);
        String motDePasse = new String(champMotDePasseCreation.getPassword());
        String confirmation = new String(champConfirmation.getPassword());

        if (prenom.isEmpty() || nom.isEmpty()) {
            afficherErreur("Le prénom et le nom sont obligatoires.");
            return;
        }
        if (login.length() < 3) {
            afficherErreur("L'identifiant doit contenir au moins 3 caractères.");
            return;
        }
        if (login.contains(" ")) {
            afficherErreur("L'identifiant ne doit pas contenir d'espace.");
            return;
        }
        if (motDePasse.length() < 4) {
            afficherErreur("Le mot de passe doit contenir au moins 4 caractères.");
            return;
        }
        if (!motDePasse.equals(confirmation)) {
            afficherErreur("Les deux mots de passe ne correspondent pas.");
            return;
        }
        if (!telephone.isEmpty() && !telephone.matches("^[0-9+().\\-\\s]{6,30}$")) {
            afficherErreur("Numéro de téléphone invalide.");
            return;
        }
        if (trouverParLogin(login) != null) {
            afficherErreur("Cet identifiant est déjà utilisé.");
            return;
        }

        EntityManager em = Database.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Utilisateur proprietaire = new Utilisateur();
            proprietaire.setRole(Role.PROPRIETAIRE);
            proprietaire.setPrenom(prenom);
            proprietaire.setNom(nom);
            proprietaire.setTelephone(telephone.isEmpty() ? null : telephone);
            proprietaire.setLogin(login);
            proprietaire.setMotDePasse(hacherMotDePasse(motDePasse));
            proprietaire.setMotDePasseTemporaire(false);
            proprietaire.setBoutiqueId(null);
            proprietaire.setCommission(null);
            proprietaire.setDateCreation(LocalDateTime.now());
            em.persist(proprietaire);
            tx.commit();
            resultat = proprietaire;
            dispose();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            afficherErreur("Impossible de créer le compte : " + messageLisible(e));
        } finally {
            em.close();
        }
    }

    private long compterUtilisateurs() {
        EntityManager em = Database.getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class);
            Long total = query.getSingleResult();
            return total != null ? total : 0L;
        } finally {
            em.close();
        }
    }

    private Utilisateur trouverParLogin(String login) {
        EntityManager em = Database.getEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.login = :login", Utilisateur.class);
            query.setParameter("login", login);
            query.setMaxResults(1);
            List<Utilisateur> resultats = query.getResultList();
            return resultats.isEmpty() ? null : resultats.get(0);
        } finally {
            em.close();
        }
    }

    private static String texte(JTextField champ) {
        return champ.getText() != null ? champ.getText().trim() : "";
    }

    private static String messageLisible(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
    }

    /**
     * Empreinte SHA-256 hexadécimale minuscule (convention du Module 1).
     */
    public static String hacherMotDePasse(String motDePasse) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] octets = digest.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(octets.length * 2);
            for (byte b : octets) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
