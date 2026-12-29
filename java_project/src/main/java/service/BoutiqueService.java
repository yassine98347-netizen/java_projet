package service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import dao.boutiqueEntities.Boutique;
import dao.boutiqueEntities.BoutiqueDao;
import dao.utilisateurEntities.Role;
import dao.utilisateurEntities.Utilisateur;

/**
 * Logique métier des boutiques (Module 2).
 *
 * Responsabilités :
 *  - créer et modifier une boutique avec validation des champs ;
 *  - garantir qu'un propriétaire ne gère que ses propres boutiques ;
 *  - lister les boutiques d'un propriétaire ou la boutique d'un réparateur.
 */
public class BoutiqueService {

    private static final int LONGUEUR_MAX_NOM = 150;
    private static final int LONGUEUR_MAX_ADRESSE = 255;
    private static final int LONGUEUR_MAX_TELEPHONE = 30;
    private static final int LONGUEUR_MAX_INFOS = 1000;
    private static final int LONGUEUR_MAX_PATENTE = 100;
    private static final Pattern FORMAT_TELEPHONE = Pattern.compile("^[0-9+().\\-\\s]{6,30}$");

    private final BoutiqueDao boutiqueDao;

    public BoutiqueService() {
        this(new BoutiqueDao());
    }

    public BoutiqueService(BoutiqueDao boutiqueDao) {
        this.boutiqueDao = Objects.requireNonNull(boutiqueDao, "boutiqueDao");
    }

    // ---------------------------------------------------------------------
    // Création / modification
    // ---------------------------------------------------------------------

    public Boutique creerBoutique(Utilisateur proprietaire,
                                  String nom,
                                  String adresse,
                                  String telephone,
                                  String informationsAdministratives,
                                  String numeroPatente) {
        verifierProprietaire(proprietaire);
        Boutique boutique = new Boutique();
        boutique.setProprietaire(proprietaire);
        appliquerEtValider(boutique, nom, adresse, telephone, informationsAdministratives, numeroPatente);
        boutique.setDateCreation(LocalDateTime.now());
        return boutiqueDao.enregistrer(boutique);
    }

    public Boutique creerBoutique(Utilisateur proprietaire, Boutique source) {
        if (source == null) {
            throw new IllegalArgumentException("Les informations de la boutique sont obligatoires.");
        }
        return creerBoutique(proprietaire,
                source.getNom(),
                source.getAdresse(),
                source.getTelephone(),
                source.getInformationsAdministratives(),
                source.getNumeroPatente());
    }

    /**
     * Modifie une boutique existante. Seul son propriétaire peut la modifier.
     * Les champs sont revalidés puis copiés sur l'entité persistée.
     */
    public Boutique modifierBoutique(Utilisateur proprietaire, Boutique boutiqueModifiee) {
        verifierProprietaire(proprietaire);
        if (boutiqueModifiee == null || boutiqueModifiee.getId() == null) {
            throw new IllegalArgumentException("La boutique à modifier est introuvable.");
        }
        Boutique existante = boutiqueDao.trouverParId(boutiqueModifiee.getId())
                .orElseThrow(() -> new IllegalArgumentException("Cette boutique n'existe plus."));
        verifierAppartenance(proprietaire, existante);
        appliquerEtValider(existante,
                boutiqueModifiee.getNom(),
                boutiqueModifiee.getAdresse(),
                boutiqueModifiee.getTelephone(),
                boutiqueModifiee.getInformationsAdministratives(),
                boutiqueModifiee.getNumeroPatente());
        return boutiqueDao.modifier(existante);
    }

    // ---------------------------------------------------------------------
    // Consultation
    // ---------------------------------------------------------------------

    public Optional<Boutique> trouverParId(Long id) {
        return boutiqueDao.trouverParId(id);
    }

    public List<Boutique> listerBoutiquesDuProprietaire(Utilisateur proprietaire) {
        if (proprietaire == null || proprietaire.getRole() != Role.PROPRIETAIRE || proprietaire.getId() == null) {
            return List.of();
        }
        return boutiqueDao.trouverParProprietaire(proprietaire.getId());
    }

    public List<Boutique> listerToutesBoutiques() {
        return boutiqueDao.trouverToutes();
    }

    /**
     * Boutiques accessibles selon le rôle de l'utilisateur connecté :
     *  - PROPRIETAIRE : toutes ses boutiques ;
     *  - REPARATEUR : uniquement sa boutique de rattachement (0 ou 1 élément).
     */
    public List<Boutique> listerBoutiquesAccessibles(Utilisateur utilisateur) {
        if (utilisateur == null || utilisateur.getRole() == null) {
            return List.of();
        }
        if (utilisateur.getRole() == Role.PROPRIETAIRE) {
            return listerBoutiquesDuProprietaire(utilisateur);
        }
        if (utilisateur.getRole() == Role.REPARATEUR) {
            return trouverBoutiqueDuReparateur(utilisateur)
                    .map(List::of)
                    .orElseGet(List::of);
        }
        return List.of();
    }

    public Optional<Boutique> trouverBoutiqueDuReparateur(Utilisateur reparateur) {
        if (reparateur == null || reparateur.getRole() != Role.REPARATEUR || reparateur.getBoutiqueId() == null) {
            return Optional.empty();
        }
        return boutiqueDao.trouverParId(reparateur.getBoutiqueId());
    }

    // ---------------------------------------------------------------------
    // Règles de gestion
    // ---------------------------------------------------------------------

    public void verifierAppartenance(Utilisateur proprietaire, Boutique boutique) {
        if (proprietaire == null || boutique == null || boutique.getProprietaire() == null
                || !Objects.equals(proprietaire.getId(), boutique.getProprietaire().getId())) {
            throw new IllegalArgumentException("Cette boutique n'appartient pas à ce propriétaire.");
        }
    }

    private void verifierProprietaire(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalStateException("Aucun utilisateur connecté.");
        }
        if (utilisateur.getRole() != Role.PROPRIETAIRE) {
            throw new IllegalArgumentException("Seul un propriétaire peut créer ou modifier une boutique.");
        }
        if (utilisateur.getId() == null) {
            throw new IllegalStateException("Le propriétaire doit être enregistré avant de gérer des boutiques.");
        }
    }

    private void appliquerEtValider(Boutique cible,
                                    String nom,
                                    String adresse,
                                    String telephone,
                                    String informationsAdministratives,
                                    String numeroPatente) {
        String nomNettoye = nettoyer(nom);
        String adresseNettoyee = nettoyer(adresse);
        String telephoneNettoye = nettoyer(telephone);
        String infosNettoyees = nettoyer(informationsAdministratives);
        String patenteNettoyee = nettoyer(numeroPatente);

        if (nomNettoye == null) {
            throw new IllegalArgumentException("Le nom de la boutique est obligatoire.");
        }
        verifierLongueur(nomNettoye, LONGUEUR_MAX_NOM, "Le nom de la boutique");
        verifierLongueur(adresseNettoyee, LONGUEUR_MAX_ADRESSE, "L'adresse");
        verifierLongueur(telephoneNettoye, LONGUEUR_MAX_TELEPHONE, "Le téléphone");
        verifierLongueur(infosNettoyees, LONGUEUR_MAX_INFOS, "Les informations administratives");
        verifierLongueur(patenteNettoyee, LONGUEUR_MAX_PATENTE, "Le numéro de patente");

        if (telephoneNettoye != null && !FORMAT_TELEPHONE.matcher(telephoneNettoye).matches()) {
            throw new IllegalArgumentException(
                    "Numéro de téléphone invalide (6 à 30 caractères : chiffres, espaces, +, -, parenthèses).");
        }

        Long proprietaireId = cible.getProprietaire() != null ? cible.getProprietaire().getId() : null;
        if (proprietaireId != null
                && boutiqueDao.existeNomPourProprietaire(nomNettoye, proprietaireId, cible.getId())) {
            throw new IllegalArgumentException("Vous avez déjà une boutique nommée « " + nomNettoye + " ».");
        }

        cible.setNom(nomNettoye);
        cible.setAdresse(adresseNettoyee);
        cible.setTelephone(telephoneNettoye);
        cible.setInformationsAdministratives(infosNettoyees);
        cible.setNumeroPatente(patenteNettoyee);
    }

    private static void verifierLongueur(String valeur, int max, String libelle) {
        if (valeur != null && valeur.length() > max) {
            throw new IllegalArgumentException(libelle + " ne doit pas dépasser " + max + " caractères.");
        }
    }

    private static String nettoyer(String valeur) {
        if (valeur == null) {
            return null;
        }
        String resultat = valeur.trim();
        return resultat.isEmpty() ? null : resultat;
    }
}
