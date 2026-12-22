package dao.utilisateurEntities;

/**
 * Rôle d'un compte sur la plateforme (Module 1 : comptes et réparateurs).
 *
 * Un seul type d'enum pour les deux acteurs du projet :
 *  - PROPRIETAIRE : un seul compte par personne, même s'il gère plusieurs boutiques.
 *                   C'est lui qui crée les boutiques, les réparateurs et les commissions.
 *  - REPARATEUR   : compte créé par un propriétaire, rattaché à UNE seule boutique,
 *                   avec son propre taux de commission et sa propre caisse.
 *
 * L'enum est stocké en VARCHAR ("PROPRIETAIRE" / "REPARATEUR") grâce à
 * @Enumerated(EnumType.STRING) dans Utilisateur — jamais sous forme de nombre (0, 1),
 * car une valeur numérique dans la BDD serait illisible et fragile.
 */
public enum Role {

    PROPRIETAIRE,
    REPARATEUR
}