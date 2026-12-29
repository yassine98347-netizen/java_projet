package service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import dao.boutiqueEntities.Boutique;
import dao.db.Database;
import dao.utilisateurEntities.Role;

/**
 * Petites statistiques agrégées utilisées par la vue globale du propriétaire.
 * Les compteurs lisent les entités des autres modules (Utilisateur, Reparation)
 * sans modifier leurs classes.
 */
public class StatistiquesService {

    /** Compteurs associés à une boutique. */
    public static final class CompteursBoutique {
        private final long nombreReparateurs;
        private final long nombreReparations;

        public CompteursBoutique(long nombreReparateurs, long nombreReparations) {
            this.nombreReparateurs = nombreReparateurs;
            this.nombreReparations = nombreReparations;
        }

        public long getNombreReparateurs() {
            return nombreReparateurs;
        }

        public long getNombreReparations() {
            return nombreReparations;
        }
    }

    /**
     * Calcule les compteurs de chaque boutique :
     *  - nombre de réparateurs rattachés (Utilisateur.boutiqueId) ;
     *  - nombre de réparations enregistrées pour le nom de la boutique.
     */
    public Map<Long, CompteursBoutique> compterPourBoutiques(List<Boutique> boutiques) {
        Map<Long, CompteursBoutique> resultats = new HashMap<>();
        if (boutiques == null || boutiques.isEmpty()) {
            return resultats;
        }
        EntityManager em = Database.getEntityManager();
        try {
            for (Boutique boutique : boutiques) {
                if (boutique == null || boutique.getId() == null) {
                    continue;
                }
                long reparateurs = compterReparateurs(em, boutique.getId());
                long reparations = compterReparations(em, boutique.getNom());
                resultats.put(boutique.getId(), new CompteursBoutique(reparateurs, reparations));
            }
        } finally {
            em.close();
        }
        return resultats;
    }

    private long compterReparateurs(EntityManager em, Long boutiqueId) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(u) FROM Utilisateur u "
                        + "WHERE u.boutiqueId = :boutiqueId AND u.role = :role",
                Long.class);
        query.setParameter("boutiqueId", boutiqueId);
        query.setParameter("role", Role.REPARATEUR);
        Long resultat = query.getSingleResult();
        return resultat != null ? resultat : 0L;
    }

    private long compterReparations(EntityManager em, String nomBoutique) {
        if (nomBoutique == null || nomBoutique.isBlank()) {
            return 0L;
        }
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(r) FROM Reparation r WHERE LOWER(r.boutique) = LOWER(:nom)",
                Long.class);
        query.setParameter("nom", nomBoutique);
        Long resultat = query.getSingleResult();
        return resultat != null ? resultat : 0L;
    }
}
