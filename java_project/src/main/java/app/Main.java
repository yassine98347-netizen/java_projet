package app;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import dao.boutiqueEntities.Boutique;
import dao.db.Database;
import dao.utilisateurEntities.Role;
import dao.utilisateurEntities.Utilisateur;
import service.BoutiqueService;
import ui.DialogueConnexion;
import ui.FenetrePrincipale;
import ui.SelecteurBoutique;
import ui.Theme;

/**
 * Point d'entrée de l'application (Module 2).
 *
 * Démarrage :
 *  1. initialisation de la base (connexion + création/mise à jour des tables) ;
 *  2. authentification (écran de connexion autonome, ou création du premier propriétaire) ;
 *  3. détermination de la boutique active (choix via SelecteurBoutique si le propriétaire en a plusieurs) ;
 *  4. ouverture de la Session puis de FenetrePrincipale avec les onglets selon le rôle.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(Database::fermer, "fermeture-base"));
        SwingUtilities.invokeLater(Main::lancer);
    }

    /**
     * Lance le flux de connexion puis ouvre la fenêtre principale.
     * Réutilisée après une déconnexion depuis FenetrePrincipale.
     */
    public static void lancer() {
        installerApparence();

        try {
            Database.initialiser();
        } catch (Exception e) {
            afficherErreurBase(e);
            return;
        }

        try {
            Utilisateur utilisateur = DialogueConnexion.afficher(null);
            if (utilisateur == null) {
                Database.fermer();
                return;
            }

            BoutiqueService boutiqueService = new BoutiqueService();
            Boutique boutiqueActive = determinerBoutiqueActive(utilisateur, boutiqueService);

            Session.ouvrir(utilisateur, boutiqueActive);

            FenetrePrincipale fenetre = new FenetrePrincipale(boutiqueService);
            fenetre.setVisible(true);
            SwingUtilities.invokeLater(fenetre::proposerCreationPremiereBoutique);
        } catch (Exception e) {
            afficherErreur("Erreur au démarrage",
                    "Une erreur est survenue lors du démarrage de l'application.\n\nDétail : " + messageLisible(e));
        }
    }

    /**
     * - PROPRIETAIRE : 0 boutique -> aucune ; 1 boutique -> automatique ;
     *                  plusieurs -> SelecteurBoutique.
     * - REPARATEUR   : sa boutique de rattachement (Utilisateur.boutiqueId).
     */
    private static Boutique determinerBoutiqueActive(Utilisateur utilisateur, BoutiqueService boutiqueService) {
        if (utilisateur.getRole() == Role.PROPRIETAIRE) {
            List<Boutique> boutiques = boutiqueService.listerBoutiquesDuProprietaire(utilisateur);
            if (boutiques.isEmpty()) {
                return null;
            }
            if (boutiques.size() == 1) {
                return boutiques.get(0);
            }
            return SelecteurBoutique.choisir(null, boutiques, null);
        }
        if (utilisateur.getRole() == Role.REPARATEUR) {
            Boutique boutique = boutiqueService.trouverBoutiqueDuReparateur(utilisateur).orElse(null);
            if (boutique == null) {
                JOptionPane.showMessageDialog(null,
                        "Votre compte réparateur n'est rattaché à aucune boutique valide.\n"
                                + "Contactez votre propriétaire pour corriger votre rattachement.",
                        "Boutique introuvable", JOptionPane.WARNING_MESSAGE);
            }
            return boutique;
        }
        return null;
    }

    private static void installerApparence() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // On reste avec le Look & Feel par défaut si le système n'en fournit pas.
        }
        Theme.installer();
    }

    private static void afficherErreurBase(Exception e) {
        afficherErreur("Connexion à la base impossible",
                "Impossible de se connecter à la base de données MySQL « reparation ».\n\n"
                        + "Vérifiez que le serveur MySQL est démarré (docker compose up -d) "
                        + "et que les identifiants de META-INF/persistence.xml sont corrects.\n\n"
                        + "Détail : " + messageLisible(e));
    }

    private static void afficherErreur(String titre, String message) {
        JOptionPane.showMessageDialog(null, message, titre, JOptionPane.ERROR_MESSAGE);
    }

    private static String messageLisible(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String message = cause.getMessage();
        return message != null && !message.isBlank() ? message : cause.getClass().getSimpleName();
    }
}
