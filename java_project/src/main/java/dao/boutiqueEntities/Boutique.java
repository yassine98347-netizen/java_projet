package dao.boutiqueEntities;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;

import dao.utilisateurEntities.Utilisateur;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Boutique gérée par un propriétaire (Module 2).
 * Table : boutique
 *
 * Une boutique appartient à un compte PROPRIETAIRE. Elle sert de périmètre
 * de filtrage à tous les autres modules (via Session.getBoutiqueActive()).
 */
@Entity
@Table(name = "boutique")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Boutique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @Column(name = "telephone", length = 30)
    private String telephone;

    /** Informations administratives libres (registre de commerce, NIF, ICE, assurance...). */
    @Column(name = "informations_administratives", length = 1000)
    private String informationsAdministratives;

    @Column(name = "numero_patente", length = 100)
    private String numeroPatente;

    /**
     * Propriétaire de la boutique.
     * La colonne est laissée nullable au niveau BDD pour rester compatible avec
     * d'éventuelles données de test des autres modules ; BoutiqueService impose
     * toujours un propriétaire valide lors de la création.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "proprietaire_id")
    private Utilisateur proprietaire;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @PrePersist
    @PreUpdate
    void avantEnregistrement() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        if (nom != null) {
            nom = nom.trim();
        }
    }

    @Override
    public String toString() {
        return nom != null ? nom : "Boutique #" + id;
    }
}
