package dao.utilisateurEntities;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Compte utilisateur de la plateforme — Module 1.
 * Table : utilisateur
 *
 * - PROPRIETAIRE : un seul compte, même s'il a plusieurs boutiques.
 * - REPARATEUR   : créé par le propriétaire, associé à une boutique,
 *                  avec son taux de commission et un mot de passe
 *                  temporaire qu'il DOIT changer à la première connexion.
 *
 * RAPPEL : le mot de passe n'est JAMAIS stocké en clair.
 * AuthService n'écrit ici que l'empreinte (hash) du mot de passe.
 */
@Entity
@Table(name = "utilisateur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                       // identifiant unique (fourni aux autres modules)

    // --- Rôle ---
    @Enumerated(EnumType.STRING)           // stocke "PROPRIETAIRE" et pas 0,1
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    // --- Identité ---
    @Column(name = "nom", length = 100)
    private String nom;

    @Column(name = "prenom", length = 100)
    private String prenom;

    @Column(name = "telephone", length = 20)
    private String telephone;

    // --- Connexion ---
    @Column(name = "login", nullable = false, length = 50, unique = true)
    private String login;                   // unique sur toute la plateforme

    @Column(name = "mot_de_passe", nullable = false, length = 255)
    @ToString.Exclude                      // jamais dans un print/log
    private String motDePasse;              // hash SHA-256, jamais en clair

    /**
     * true tant que le réparateur n'a pas changé le mot de passe
     * temporaire fixé par le propriétaire → changement OBLIGATOIRE
     * à la première connexion (DialogueChangementMotDePasse).
     * Reste false pour le propriétaire.
     */
    @Column(name = "mot_de_passe_temporaire", nullable = false)
    private boolean motDePasseTemporaire = true;

    // --- Rempli uniquement pour un REPARATEUR (null pour le propriétaire) ---
    @Column(name = "boutique_id")
    private Long boutiqueId;                // boutique de rattachement (→ @ManyToOne Boutique plus tard)

    @Column(name = "commission")
    private Double commission;              // taux en % (ex. 20.0 = 20 %) — null pour le propriétaire

    // --- Historique ---
    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();
}