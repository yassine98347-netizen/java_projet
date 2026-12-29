package dao.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import javax.persistence.PersistenceException;

import org.hibernate.exception.JDBCConnectionException;

/**
 * Infrastructure de persistance commune à tous les modules (Module 2).
 *
 * - Initialise l'EntityManagerFactory de l'unité de persistance "reparation".
 * - Hibernate crée / met à jour les tables (hibernate.hbm2ddl.auto=update).
 * - Fournit des EntityManager courts et un utilitaire de transaction.
 *
 * Les autres modules doivent passer par Database.getEntityManager() (JPA)
 * ou DbConnection.getConnection() (JDBC) pour accéder à la base.
 */
public final class Database {

    public static final String UNITE_PERSISTANCE = "reparation";

    private static EntityManagerFactory entityManagerFactory;

    private Database() {
    }

    /**
     * Initialise la connexion JPA et déclenche la création / mise à jour des tables.
     * Peut être appelée plusieurs fois sans risque.
     */
    public static synchronized void initialiser() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            return;
        }
        try {
            entityManagerFactory = Persistence.createEntityManagerFactory(UNITE_PERSISTANCE);
        } catch (PersistenceException e) {
            entityManagerFactory = null;
            throw new IllegalStateException(
                    "Impossible de se connecter à la base de données MySQL « reparation » "
                            + "ou de créer les tables. Vérifiez que MySQL est démarré "
                            + "(docker compose up -d) et la configuration de META-INF/persistence.xml.",
                    e);
        }
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (entityManagerFactory == null || !entityManagerFactory.isOpen()) {
            initialiser();
        }
        return entityManagerFactory;
    }

    /**
     * Ouvre un nouvel EntityManager. L'appelant est responsable de le fermer
     * (try-with-resources ou bloc finally).
     */
    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /**
     * Exécute un travail dans une transaction et retourne son résultat.
     * En cas d'erreur, la transaction est annulée puis l'exception est relancée.
     */
    public static <T> T executerDansTransaction(Function<EntityManager, T> travail) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultat = travail.apply(em);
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
     * Teste la connexion JDBC (utilisé par l'interface pour afficher l'état).
     */
    public static boolean testerConnexion() {
        try (Connection connexion = DbConnection.getConnection()) {
            return connexion != null && connexion.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Indique si l'erreur (ou l'une de ses causes) est un problème de connexion MySQL.
     */
    public static boolean estErreurDeConnexion(Throwable erreur) {
        Throwable cause = erreur;
        while (cause != null) {
            if (cause instanceof JDBCConnectionException || cause instanceof SQLException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    /**
     * Ferme proprement l'EntityManagerFactory (à l'arrêt de l'application).
     */
    public static synchronized void fermer() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
        entityManagerFactory = null;
    }
}
