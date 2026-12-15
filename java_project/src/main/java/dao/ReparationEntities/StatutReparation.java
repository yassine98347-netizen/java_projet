package dao.ReparationEntities;

/**
 * Les états possibles d'une réparation.
 * RAPPEL du cahier des charges : le statut se modifie UNIQUEMENT
 * via ReparationService.changerStatut() — jamais ailleurs.
 */
public enum StatutReparation {

    EN_ATTENTE,   // dossier créé, pas encore pris en charge
    EN_COURS,     // réparation en cours chez le réparateur
    TERMINEE,     // réparation finie, en attente du retrait
    LIVREE        // appareil récupéré par le client
}