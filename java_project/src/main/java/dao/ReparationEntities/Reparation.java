package dao.ReparationEntities;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Le dossier de réparation — cœur du module 3.
 * Table : reparation
 */
@Entity
@Table(name = "reparation")
@Getter
@Setter
@ToString
public class Reparation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                     // identifiant (fourni aux autres modules)

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;  // date de création du dossier

    // --- Informations financières de départ ---
    @Column(name = "cout")
    private Double cout;                 // coût total estimé

    @Column(name = "avance")
    private Double avance;               // acompte versé par le client (part vers la caisse)

    @Column(name = "reste_a_payer")
    private Double resteAPayer;          // cout - avance (calculé par ReparationService)

    @Enumerated(EnumType.STRING)         // stocke "EN_ATTENTE" et pas 0,1,2...
    @Column(name = "statut")
    private StatutReparation statut;     // statut courant

    // --- Associations ---
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "client_id")
    private Client client;               // le client déposeur (1)

    @OneToMany(mappedBy = "reparation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appareil> appareils = new ArrayList<>(); // 1 ou plusieurs (N)

    // --- Pour le filtrage par rôle (réparateur / propriétaire) ---
    @Column(name = "reparateur", length = 100)
    private String reparateur;           // login du réparateur qui a créé le dossier

    @Column(name = "boutique", length = 100)
    private String boutique;             // boutique du réparateur
}