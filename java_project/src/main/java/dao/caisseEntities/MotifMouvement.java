package dao.caisseEntities;

import lombok.Getter;

@Getter
public enum MotifMouvement {

    AVANCE("Avance"),
    PAIEMENT("Paiement"),
    COMMISSION("Commission"),
    RETRAIT("Retrait"),
    AJOUT("Ajout d'argent"),
    AUTRE("Autre");

    private final String libelle;

    MotifMouvement(String libelle) {
        this.libelle = libelle;
    }
}