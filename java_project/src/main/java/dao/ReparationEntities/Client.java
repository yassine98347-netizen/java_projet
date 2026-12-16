package dao.ReparationEntities;

import java.util.List;
import java.util.ArrayList;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.OneToMany;


/**
 * Client déposant un appareil — SANS compte (pas de login/mot de passe).
 * Table : client
 */

@Entity
@Table(name = "client")
@Getter
@Setter
@ToString
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;            // identifiant unique (généré par la BDD)

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;         // nom complet du client

    @Column(name = "telephone", length = 20)
    private String telephone;   // numéro de téléphone

    @Column(name = "adresse", length = 255)
    private String adresse;     // adresse postale
    
    /** Les réparations de ce client (0..*) — côté inverse de Reparation.client */
    @OneToMany(mappedBy = "client", fetch = FetchType.LAZY)
    @ToString.Exclude          // évite la boucle infinie Client → Reparation → Client
    private List<Reparation> reparations = new ArrayList<>();
}