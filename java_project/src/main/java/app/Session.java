package app;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import dao.boutiqueEntities.Boutique;
import dao.utilisateurEntities.Role;
import dao.utilisateurEntities.Utilisateur;

/**
 * Session applicative commune (Module 2) : utilisateur connecté + boutique active.
 *
 * Tous les modules doivent filtrer leurs requêtes avec
 * Session.getBoutiqueActive() / Session.getBoutiqueActiveId().
 * L'interface peut s'abonner aux changements de boutique active via
 * Session.ajouterEcouteurBoutiqueActive(...).
 */
public final class Session {

    private static Utilisateur utilisateurConnecte;
    private static Boutique boutiqueActive;

    private static final List<Consumer<Boutique>> ECOUTEURS_BOUTIQUE = new CopyOnWriteArrayList<>();

    private Session() {
    }

    /**
     * Ouvre une session pour un utilisateur et sa boutique active (éventuellement null).
     */
    public static void ouvrir(Utilisateur utilisateur, Boutique boutique) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur connecté est obligatoire.");
        }
        utilisateurConnecte = utilisateur;
        boutiqueActive = boutique;
        notifierEcouteurs();
    }

    public static void connecter(Utilisateur utilisateur) {
        ouvrir(utilisateur, null);
    }

    /**
     * Ferme la session (déconnexion) et réinitialise les écouteurs.
     */
    public static void fermer() {
        utilisateurConnecte = null;
        boutiqueActive = null;
        notifierEcouteurs();
        ECOUTEURS_BOUTIQUE.clear();
    }

    public static Utilisateur getUtilisateur() {
        return utilisateurConnecte;
    }

    /** Alias explicite de getUtilisateur(). */
    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static Long getUtilisateurId() {
        return utilisateurConnecte != null ? utilisateurConnecte.getId() : null;
    }

    public static Role getRole() {
        return utilisateurConnecte != null ? utilisateurConnecte.getRole() : null;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public static boolean estProprietaire() {
        return getRole() == Role.PROPRIETAIRE;
    }

    public static boolean estReparateur() {
        return getRole() == Role.REPARATEUR;
    }

    public static Boutique getBoutiqueActive() {
        return boutiqueActive;
    }

    public static Long getBoutiqueActiveId() {
        return boutiqueActive != null ? boutiqueActive.getId() : null;
    }

    public static boolean aUneBoutiqueActive() {
        return boutiqueActive != null && boutiqueActive.getId() != null;
    }

    /**
     * Change la boutique active et prévient tous les panneaux abonnés
     * (la boutique peut être null pour « aucune »).
     */
    public static void setBoutiqueActive(Boutique boutique) {
        boutiqueActive = boutique;
        notifierEcouteurs();
    }

    /** Alias de setBoutiqueActive. */
    public static void changerBoutiqueActive(Boutique boutique) {
        setBoutiqueActive(boutique);
    }

    /**
     * Abonne un panneau aux changements de boutique active.
     * L'écouteur est appelé avec la nouvelle boutique active (ou null).
     */
    public static void ajouterEcouteurBoutiqueActive(Consumer<Boutique> ecouteur) {
        if (ecouteur != null && !ECOUTEURS_BOUTIQUE.contains(ecouteur)) {
            ECOUTEURS_BOUTIQUE.add(ecouteur);
        }
    }

    public static void retirerEcouteurBoutiqueActive(Consumer<Boutique> ecouteur) {
        ECOUTEURS_BOUTIQUE.remove(ecouteur);
    }

    private static void notifierEcouteurs() {
        for (Consumer<Boutique> ecouteur : ECOUTEURS_BOUTIQUE) {
            try {
                ecouteur.accept(boutiqueActive);
            } catch (RuntimeException e) {
                // Un panneau défaillant ne doit pas bloquer le changement de boutique.
                e.printStackTrace();
            }
        }
    }

    /**
     * Comparaison tolérante aux null de deux boutiques (utilitaire pour l'interface).
     */
    public static boolean memeBoutique(Boutique a, Boutique b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        if (a.getId() != null && b.getId() != null) {
            return Objects.equals(a.getId(), b.getId());
        }
        return false;
    }
}
