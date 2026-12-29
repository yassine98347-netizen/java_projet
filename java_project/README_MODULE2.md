# Module 2 — Boutiques & infrastructure

Ce module gère les boutiques du propriétaire et fournit le socle technique commun
(connexion MySQL/JPA, création des tables, session, fenêtre principale à onglets).

## Ce qui est livré

- **Création / modification d'une boutique** : nom, adresse, téléphone, informations
  administratives, numéro de patente (avec validations et contrôle des doublons par propriétaire).
- **Choix de la boutique active** lorsqu'un propriétaire possède plusieurs boutiques
  (`SelecteurBoutique`, également accessible depuis l'en-tête et le menu `Fichier`).
- **Vue globale du propriétaire** : indicateurs et tableau comparatif de toutes ses boutiques
  (réparateurs et réparations par boutique, boutique active).
- **Connexion à la base et création / mise à jour des tables** via Hibernate
  (`hibernate.hbm2ddl.auto=update`) à partir de `META-INF/persistence.xml`.
- **Fenêtre principale avec onglets selon le rôle** :
  - `PROPRIETAIRE` : `Vue globale`, `Boutiques`
  - `REPARATEUR` : `Mon espace` (sa boutique de rattachement)
- **Authentification de secours** : au premier lancement (table `utilisateur` vide), un écran
  crée le compte `PROPRIETAIRE` initial ; les fois suivantes, un écran de connexion vérifie
  le login et le hash SHA-256 du mot de passe. Quand le Module 1 fournira son `AuthService`,
  il suffira de remplacer l'appel à `DialogueConnexion.afficher(...)` dans `app.Main`.

## Classes

| Rôle | Classe | Package |
|---|---|---|
| Modèle | `Boutique` | `dao.boutiqueEntities` |
| Accès aux données | `BoutiqueDao` | `dao.boutiqueEntities` |
| Logique métier | `BoutiqueService` | `service` |
| Statistiques vue globale | `StatistiquesService` | `service` |
| Infrastructure | `Database` | `dao.db` |
| Infrastructure | `Session`, `Main` | `app` |
| Interface | `FenetrePrincipale`, `PanelBoutiques`, `DialogueBoutique`, `SelecteurBoutique`, `PanelVueGlobale` | `ui` |
| Interface (extras) | `DialogueConnexion`, `Theme` | `ui` |

### Table `boutique`

| Colonne | Type | Remarque |
|---|---|---|
| `id` | BIGINT | clé primaire auto-incrémentée |
| `nom` | VARCHAR(150) | obligatoire, unique par propriétaire |
| `adresse` | VARCHAR(255) | facultatif |
| `telephone` | VARCHAR(30) | facultatif, format contrôlé |
| `informations_administratives` | VARCHAR(1000) | facultatif |
| `numero_patente` | VARCHAR(100) | facultatif |
| `proprietaire_id` | BIGINT | FK vers `utilisateur.id` |
| `date_creation` | DATETIME | renseignée automatiquement |

Les classes déjà poussées par les autres modules (`Utilisateur`, `Role`, `Caisse`,
`MouvementCaisse`, `Historique`, `Reparation`, etc.) n'ont pas été modifiées.
`persistence.xml` déclare désormais toutes les entités `@Entity` pour que toutes les tables
soient créées dès le démarrage du module.

## Lancer l'application

1. Démarrer MySQL : `docker compose up -d` (base `reparation`, `root` / `admin`).
2. Compiler le projet puis exécuter la classe **`app.Main`** (JDK 21 requis par le `pom.xml`).
3. Premier lancement : créer le compte propriétaire, puis créer sa première boutique.
4. Lancements suivants : se connecter ; si le propriétaire a plusieurs boutiques, le
   sélecteur de boutique active s'affiche.

La configuration de connexion se trouve dans `src/main/resources/META-INF/persistence.xml`
(et `dao.db.DbConnection` pour le test JDBC).

## API fournie aux autres modules

### Base de données

```java
EntityManager em = Database.getEntityManager();          // à fermer dans un finally
Database.executerDansTransaction(em -> { ... return resultat; });
Database.testerConnexion();
```

### Session (utilisateur connecté + boutique active)

```java
Utilisateur u = Session.getUtilisateur();          // ou getUtilisateurConnecte()
Boutique active = Session.getBoutiqueActive();
Long boutiqueId = Session.getBoutiqueActiveId();
Session.estProprietaire();  Session.estReparateur();

// Être prévenu quand le propriétaire change de boutique active :
Session.ajouterEcouteurBoutiqueActive(boutique -> rechargerMesDonnees());
```

Toutes les requêtes des autres modules doivent être filtrées par la boutique active
(`Session.getBoutiqueActive()` / `Session.getBoutiqueActiveId()`).

### Ajout d'onglets dans la fenêtre principale

```java
public void lancerApresConnexion(FenetrePrincipale fenetre) {
    fenetre.ajouterOnglet("Réparations", new PanelReparations()); // tous les rôles
    fenetre.ajouterOngletProprietaire("Caisse", new PanelCaisse());
    fenetre.ajouterOngletReparateur("Mes réparations", new PanelMesReparations());
    // ou : fenetre.ajouterOnglet("Caisse", panel, Role.PROPRIETAIRE, Role.REPARATEUR);
    fenetre.selectionnerOnglet("Réparations");
}
```

Autres méthodes utiles : `getOnglets()`, `retirerOnglet(Component)`,
`getPanelBoutiques()`, `getPanelVueGlobale()`.

### Service boutiques

```java
BoutiqueService service = new BoutiqueService();
Boutique b = service.creerBoutique(proprietaire, nom, adresse, telephone, infosAdmin, patente);
service.modifierBoutique(proprietaire, boutiqueModifiee);
List<Boutique> mesBoutiques = service.listerBoutiquesDuProprietaire(proprietaire);
List<Boutique> accessibles = service.listerBoutiquesAccessibles(utilisateur);
Optional<Boutique> boutiqueDuReparateur = service.trouverBoutiqueDuReparateur(reparateur);
```
