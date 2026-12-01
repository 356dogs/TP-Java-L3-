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
import java.util.function.Consumer;

import fr.uphf.TPJAVA.Zone;

// Exécute une mission de manière asynchrone et expose son état et sa progression.
public final class GestionThreadMission implements AutoCloseable {
    private final Mission mission;
    private final ExecutorService executor;
    private final boolean possedeExecutor;
    private final Consumer<Mission> apresSimulation;
    private volatile Future<Boolean> simulation;

    // Crée un gestionnaire autonome avec son propre thread d'exécution.
    public GestionThreadMission(Mission mission) {
        this(mission, Executors.newSingleThreadExecutor(), true, terminee -> { });
    }

    // Utilise un exécuteur partagé, dont le cycle de vie reste géré par l'appelant.
    public GestionThreadMission(Mission mission, ExecutorService executor) {
        this(mission, executor, false, terminee -> { });
    }

    public GestionThreadMission(Mission mission, ExecutorService executor,
            Consumer<Mission> apresSimulation) {
        this(mission, executor, false, apresSimulation);
    }

    private GestionThreadMission(Mission mission, ExecutorService executor,
            boolean possedeExecutor, Consumer<Mission> apresSimulation) {
        this.mission = Objects.requireNonNull(mission, "La mission ne peut pas être null.");
        this.executor = Objects.requireNonNull(executor, "L'exécuteur ne peut pas être null.");
        this.possedeExecutor = possedeExecutor;
        this.apresSimulation = Objects.requireNonNull(apresSimulation,
                "Le traitement de fin ne peut pas être null.");
    }

    // Lance la simulation une seule fois et renvoie false si elle ne peut pas démarrer.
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
            boolean reussie = new SimulationMission(mission).lancerSimulation();
            apresSimulation.accept(mission);
            return reussie;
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

    public boolean estTerminee() {
        Future<Boolean> execution = simulation;
        return execution != null && execution.isDone();
    }

    public int getProgressionPourcentage() {
        List<Zone> zones = mission.getListeZone();
        if (zones.isEmpty()) {
            return 0;
        }
        long explorees = zones.stream()
                .filter(zone -> zone.aEteCartographie() || zone.aEteLootee())
                .count();
        return (int) (explorees * 100 / zones.size());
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

    public boolean attendreFin() throws InterruptedException, ExecutionException {
        Future<Boolean> execution = simulation;
        if (execution == null) {
            throw new IllegalStateException("La mission n'a pas encore été lancée.");
        }
        return execution.get();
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
