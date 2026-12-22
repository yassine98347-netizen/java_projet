package dao.historiqueEntities;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.*;

@Entity
@Table(name = "historique")
@Getter @Setter @NoArgsConstructor
public class Historique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_heure", nullable = false, updatable = false)
    private LocalDateTime dateHeure;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_operation", nullable = false, length = 40)
    private TypeOperation typeOperation;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "utilisateur", length = 100)
    private String utilisateur;

    @Column(name = "boutique", length = 100)
    private String boutique;

    @Column(name = "reparation_id")
    private Long reparationId;

    @PrePersist
    void avantInsertion() {
        if (dateHeure == null) dateHeure = LocalDateTime.now();
    }
}