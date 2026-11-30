package fr.uphf.TPJAVA.GestionMission;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import fr.uphf.TPJAVA.Zone;


// Exécute une mission de manière asynchrone et expose son état ainsi que sa progression.
public final class GestionThreadMission implements AutoCloseable {
    private final Mission mission;
    private final ExecutorService executor;
    private final boolean possedeExecutor;
    private volatile Future<Boolean> simulation;

    /**
     * Crée un gestionnaire autonome avec son propre thread d'exécution.
     * Utilisez le constructeur avec exécuteur partagé pour gérer plusieurs missions.
     */
    public GestionThreadMission(Mission mission) {
        this(mission, Executors.newSingleThreadExecutor(), true);
    }

    /**
     * Utilise un exécuteur partagé afin que l'appelant puisse limiter le nombre
     * global de missions exécutées simultanément.
     */
    public GestionThreadMission(Mission mission, ExecutorService executor) {
        this(mission, executor, false);
    }

    private GestionThreadMission(Mission mission, ExecutorService executor, boolean possedeExecutor) {
        this.mission = Objects.requireNonNull(mission, "La mission ne peut pas être null.");
        this.executor = Objects.requireNonNull(executor, "L'exécuteur ne peut pas être null.");
        this.possedeExecutor = possedeExecutor;
    }

    /**
     * Lance cette mission au plus une fois. Renvoie false si elle est invalide
     * ou a déjà été lancée.
     */
    public synchronized boolean lancerMission() {
        if (simulation != null) {
            return false;
        }

        Mission.StatutMission statut = mission.getEtatMission();
        if (statut == Mission.StatutMission.EN_CONCEPTION) {
            if (!mission.setStatutPLANIFIEE()) {
                return false;
            }
        } else if (statut != Mission.StatutMission.PLANIFIEE) {
            return false;
        }

        if (!mission.setStatutEN_COURS()) {
            return false;
        }

        try {
            simulation = executor.submit(this::executerSimulation);
            return true;
        } catch (RejectedExecutionException exception) {
            mission.setStatutECHEC();
            throw exception;
        }
    }

    private boolean executerSimulation() {
        try {
            return new SimulationMission(mission).lancerSimulation();
        } catch (RuntimeException exception) { // cas d'éxeption si il y a une erreur
            if (mission.getEtatMission() == Mission.StatutMission.EN_COURS) {
                mission.setStatutECHEC();
            }
            throw exception;
        }
    }

    public Mission.StatutMission getEtatMission() {
        return mission.getEtatMission();
    }

    public boolean estEnCours() {
        Future<Boolean> execution = simulation;
        return execution != null && !execution.isDone();
    }

    public boolean attendreFin(long delai, TimeUnit unite)
            throws InterruptedException, ExecutionException, TimeoutException {
        Objects.requireNonNull(unite, "L'unité de temps ne peut pas être null.");
        Future<Boolean> execution = simulation;
        if (execution == null) {
            throw new IllegalStateException("La mission n'a pas encore été lancée.");
        }
        return execution.get(delai, unite);
    }

    @Override
    public void close() {
        if (!possedeExecutor) {
            return;
        }
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Le thread de simulation ne s'est pas arrêté.");
                }
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
