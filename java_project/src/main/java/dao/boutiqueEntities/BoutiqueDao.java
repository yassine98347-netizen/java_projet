package dao.boutiqueEntities;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;

import dao.db.Database;

/**
 * Accès aux données de la table boutique (Module 2).
 * Chaque méthode ouvre une EntityManager courte et gère sa propre transaction.
 */
public class BoutiqueDao {

    /**
     * Enregistre une nouvelle boutique (id null) ou met à jour une boutique existante.
     */
    public Boutique enregistrer(Boutique boutique) {
        if (boutique == null) {
            throw new IllegalArgumentException("La boutique ne peut pas être nulle.");
        }
        EntityManager em = Database.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Boutique resultat;
            if (boutique.getId() == null) {
                em.persist(boutique);
                resultat = boutique;
            } else {
                resultat = em.merge(boutique);
            }
            tx.commit();
            return resultat;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Met à jour une boutique existante (doit déjà posséder un id).
     */
    public Boutique modifier(Boutique boutique) {
        if (boutique == null || boutique.getId() == null) {
            throw new IllegalArgumentException("Impossible de modifier une boutique sans identifiant.");
        }
        return enregistrer(boutique);
    }

    public Optional<Boutique> trouverParId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        EntityManager em = Database.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Boutique.class, id));
        } finally {
            em.close();
        }
    }

    public List<Boutique> trouverToutes() {
        EntityManager em = Database.getEntityManager();
        try {
            TypedQuery<Boutique> query = em.createQuery(
                    "SELECT b FROM Boutique b ORDER BY b.nom ASC", Boutique.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Boutique> trouverParProprietaire(Long proprietaireId) {
        if (proprietaireId == null) {
            return List.of();
        }
        EntityManager em = Database.getEntityManager();
        try {
            TypedQuery<Boutique> query = em.createQuery(
                    "SELECT b FROM Boutique b WHERE b.proprietaire.id = :proprietaireId ORDER BY b.nom ASC",
                    Boutique.class);
            query.setParameter("proprietaireId", proprietaireId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public Optional<Boutique> trouverParNomEtProprietaire(String nom, Long proprietaireId) {
        if (nom == null || proprietaireId == null) {
            return Optional.empty();
        }
        EntityManager em = Database.getEntityManager();
        try {
            TypedQuery<Boutique> query = em.createQuery(
                    "SELECT b FROM Boutique b WHERE LOWER(b.nom) = LOWER(:nom) "
                            + "AND b.proprietaire.id = :proprietaireId",
                    Boutique.class);
            query.setParameter("nom", nom.trim());
            query.setParameter("proprietaireId", proprietaireId);
            query.setMaxResults(1);
            List<Boutique> resultats = query.getResultList();
            return resultats.isEmpty() ? Optional.empty() : Optional.of(resultats.get(0));
        } finally {
            em.close();
        }
    }

    /**
     * Indique si le propriétaire possède déjà une boutique portant ce nom
     * (en ignorant éventuellement une boutique lors d'une modification).
     */
    public boolean existeNomPourProprietaire(String nom, Long proprietaireId, Long idAExclure) {
        if (nom == null || proprietaireId == null) {
            return false;
        }
        EntityManager em = Database.getEntityManager();
        try {
            String jpql = "SELECT COUNT(b) FROM Boutique b WHERE LOWER(b.nom) = LOWER(:nom) "
                    + "AND b.proprietaire.id = :proprietaireId";
            if (idAExclure != null) {
                jpql += " AND b.id <> :idAExclure";
            }
            TypedQuery<Long> query = em.createQuery(jpql, Long.class);
            query.setParameter("nom", nom.trim());
            query.setParameter("proprietaireId", proprietaireId);
            if (idAExclure != null) {
                query.setParameter("idAExclure", idAExclure);
            }
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public long compterParProprietaire(Long proprietaireId) {
        if (proprietaireId == null) {
            return 0;
        }
        EntityManager em = Database.getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(b) FROM Boutique b WHERE b.proprietaire.id = :proprietaireId",
                    Long.class);
            query.setParameter("proprietaireId", proprietaireId);
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }
}
