package dao.historiqueEntities;

public enum TypeOperation {
    CONNEXION("Connexion"),
    CREATION_REPARATEUR("Création réparateur"),
    MODIFICATION_COMMISSION("Modification commission"),
    CREATION_BOUTIQUE("Création boutique"),
    CREATION_REPARATION("Création réparation"),
    CHANGEMENT_STATUT("Changement d'état"),
    ANNULATION("Annulation"),
    AVANCE("Avance"),
    PAIEMENT("Paiement"),
    COMMISSION("Commission"),
    RETRAIT("Retrait"),
    AJOUT_ARGENT("Ajout d'argent"),
    CORRECTION_CAISSE("Correction de caisse"),
    AUTRE("Autre");

    private final String libelle;

    TypeOperation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}