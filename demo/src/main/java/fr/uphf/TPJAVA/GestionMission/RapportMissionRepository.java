package fr.uphf.TPJAVA.GestionMission;

import java.util.List;
import java.util.Objects;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class RapportMissionRepository implements AutoCloseable {
    private final EntityManagerFactory entityManagerFactory;

    public RapportMissionRepository() {
        this.entityManagerFactory = Persistence.createEntityManagerFactory("astroUPHF");
    }

    public RapportMission enregistrer(RapportMission rapport) {
        Objects.requireNonNull(rapport, "Le rapport ne peut pas être null.");
        EntityManager manager = entityManagerFactory.createEntityManager();
        try {
            manager.getTransaction().begin();
            manager.persist(rapport);
            manager.getTransaction().commit();
            return rapport;
        } catch (RuntimeException exception) {
            if (manager.getTransaction().isActive()) {
                manager.getTransaction().rollback();
            }
            throw new IllegalStateException("Impossible d'enregistrer le rapport de mission.", exception);
        } finally {
            manager.close();
        }
    }

    public List<RapportMission> trouverTous() {
        EntityManager manager = entityManagerFactory.createEntityManager();
        try {
            return manager.createQuery(
                    "select rapport from RapportMission rapport order by rapport.dateRapport desc",
                    RapportMission.class).getResultList();
        } finally {
            manager.close();
        }
    }

    public List<RapportMission> trouverParCorpsCeleste(String corpsCeleste) {
        Objects.requireNonNull(corpsCeleste, "Le corps céleste ne peut pas être null.");
        EntityManager manager = entityManagerFactory.createEntityManager();
        try {
            return manager.createQuery(
                    "select rapport from RapportMission rapport "
                            + "where rapport.corpsCeleste = :corps order by rapport.dateRapport desc",
                    RapportMission.class)
                    .setParameter("corps", corpsCeleste)
                    .getResultList();
        } finally {
            manager.close();
        }
    }

    @Override
    public void close() {
        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}
