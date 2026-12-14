package dao.ReparationEntities;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Appareil déposé par le client pour réparation.
 * Une réparation peut contenir un ou plusieurs appareils.
 * Table : appareil
 */
@Entity
@Table(name = "appareil")
@Getter
@Setter
@ToString
public class Appareil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;            // identifiant unique

    @Column(name = "type", nullable = false, length = 50)
    private String type;        // ex : "Téléphone", "Ordinateur", "Tablette"

    @Column(name = "numero_serie", length = 100)
    private String numeroSerie; // optionnel

    @Column(name = "probleme", length = 255)
    private String probleme;    // panne décrite (le "problème" du cahier des charges)

    // L'appareil appartient à UNE réparation (côté "N" de la relation 1-N)
    @ManyToOne
    @JoinColumn(name = "reparation_id", nullable = false)
    @ToString.Exclude          // évite un boucle infinie dans toString()
    private Reparation reparation;
}