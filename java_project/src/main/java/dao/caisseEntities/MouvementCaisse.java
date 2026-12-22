package dao.caisseEntities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import dao.boutiqueEntities.Boutique;
import dao.ReparationEntities.Reparation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "mouvement_caisse")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MouvementCaisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "montant", precision = 10, scale = 2, nullable = false)
    private BigDecimal montant;

  
    @Enumerated(EnumType.STRING)
    @Column(name = "motif", nullable = false)
    private MotifMouvement motif;

    
    @Column(name = "personne_concernee")
    private String personneConcernee;

    
    @ManyToOne
    @JoinColumn(name = "caisse_id", nullable = false)
    private Caisse caisse;

    
    @ManyToOne
    @JoinColumn(name = "boutique_id", nullable = false)
    private Boutique boutique;

    
    @ManyToOne
    @JoinColumn(name = "reparation_id")
    private Reparation reparation;

    
    @ManyToOne
    @JoinColumn(name = "mouvement_corrige_id")
    private MouvementCaisse mouvementCorrige;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure = LocalDateTime.now();
}