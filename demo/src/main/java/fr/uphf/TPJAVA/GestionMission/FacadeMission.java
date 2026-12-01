package fr.uphf.TPJAVA.GestionMission;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;
import java.util.logging.Logger;

import fr.uphf.TPJAVA.CorpsCeleste;
import fr.uphf.TPJAVA.DirecteurMission;
import fr.uphf.TPJAVA.Parametre;

public final class FacadeMission implements AutoCloseable {
    private static final Logger LOGGER = Logger.getLogger(FacadeMission.class.getName());

    private final List<Mission> missions = new ArrayList<>();
    private final Map<Mission, GestionThreadMission> executions = new LinkedHashMap<>();
    private final Set<Mission> erreursSignalees = Collections.newSetFromMap(new IdentityHashMap<>());
    private final ExecutorService executor = Executors.newFixedThreadPool(Parametre.getLimiteMissionsEnCours());
    private final RapportMissionRepository rapports = new RapportMissionRepository();

    public FacadeMission() {
    }

    public synchronized void ajouterMission(Mission mission) {
        Mission nouvelleMission = Objects.requireNonNull(mission,
                "La mission ne peut pas être null.");
        if (!missions.contains(nouvelleMission)) {
            missions.add(nouvelleMission);
        }
    }

    public Mission creerMission(String nom, CorpsCeleste corpsCeleste, LocalDate date,
            int budget, DirecteurMission directeurMission) {
        Mission mission = new Mission(nom, corpsCeleste, date, budget, directeurMission);
        ajouterMission(mission);
        return mission;
    }

    public synchronized void planifierMission(Mission mission) {
        Mission missionGeree = exigerMissionGeree(mission);
        if (missionGeree.getEtatMission() != Mission.StatutMission.EN_CONCEPTION
                || !missionGeree.setStatutPLANIFIEE()) {
            throw new IllegalStateException("La mission n'est pas valide ou n'est pas en conception.");
        }
        LOGGER.info("Mission planifiée : " + missionGeree.getNom() + ".");
    }

    public synchronized void lancerMission(Mission mission) {
        Mission missionGeree = exigerMissionGeree(mission);
        long enCours = executions.values().stream().filter(GestionThreadMission::estEnCours).count();
        if (enCours >= Parametre.getLimiteMissionsEnCours()) {
            throw new IllegalStateException("Le nombre maximal de missions en cours est atteint.");
        }
        if (missionGeree.getEtatMission() != Mission.StatutMission.PLANIFIEE) {
            throw new IllegalStateException("La mission doit être planifiée avant son lancement.");
        }
        if (!ressourcesDisponibles(missionGeree)) {
            throw new IllegalStateException("Les ressources de la mission sont déjà utilisées.");
        }

        GestionThreadMission execution = new GestionThreadMission(missionGeree, executor,
                this::enregistrerRapportAutomatiquement);
        if (!execution.lancerMission()) {
            throw new IllegalStateException("La mission n'a pas pu démarrer.");
        }
        executions.put(missionGeree, execution);
        LOGGER.info("Mission lancée en arrière-plan : " + missionGeree.getNom() + ".");
    }

    public synchronized void lancerProchaineMission() {
        Mission mission = missions.stream()
                .filter(candidate -> candidate.getEtatMission() == Mission.StatutMission.PLANIFIEE)
                .filter(this::ressourcesDisponibles)
                .min(Comparator.comparing(Mission::getDate))
                .orElseThrow(() -> new IllegalStateException("Aucune mission planifiée disponible."));

        lancerMission(mission);
    }

    public synchronized Map<Mission, Integer> getProgressionsMissionsEnCours() {
        signalerErreursDeSimulation();
        Map<Mission, Integer> progressions = new LinkedHashMap<>();
        for (Mission mission : missions) {
            if (mission.getEtatMission() == Mission.StatutMission.EN_COURS) {
                GestionThreadMission execution = executions.get(mission);
                if (execution != null) {
                    progressions.put(mission, execution.getProgressionPourcentage());
                }
            }
        }
        return Collections.unmodifiableMap(progressions);
    }

    public boolean attendreFin(Mission mission)
            throws InterruptedException, ExecutionException {
        GestionThreadMission execution;
        synchronized (this) {
            Mission missionGeree = exigerMissionGeree(mission);
            execution = executions.get(missionGeree);
        }
        if (execution == null) {
            throw new IllegalStateException("La mission n'a pas encore été lancée.");
        }
        return execution.attendreFin();
    }

    public List<RapportMission> chargerRapports() {
        return rapports.trouverTous();
    }

    private Mission exigerMissionGeree(Mission mission) {
        Mission missionValidee = Objects.requireNonNull(mission, "La mission ne peut pas être null.");
        if (!missions.contains(missionValidee)) {
            throw new IllegalArgumentException("La mission n'est pas gérée par cette façade.");
        }
        return missionValidee;
    }

    private boolean ressourcesDisponibles(Mission mission) {
        for (Map.Entry<Mission, GestionThreadMission> entree : executions.entrySet()) {
            if (!entree.getValue().estEnCours()) {
                continue;
            }
            Mission active = entree.getKey();
            if (mission.getDirecteurMission().equals(active.getDirecteurMission())
                    || intersecte(mission.getListeOperateurs(), active.getListeOperateurs())
                    || intersecte(mission.getListeCadets(), active.getListeCadets())
                    || intersecte(mission.getListeVehiculesMission(),
                            active.getListeVehiculesMission())) {
                return false;
            }
        }
        return true;
    }

    private boolean intersecte(List<?> premiere, List<?> seconde) {
        return premiere.stream().anyMatch(seconde::contains);
    }

    private void signalerErreursDeSimulation() {
        for (Map.Entry<Mission, GestionThreadMission> entree : executions.entrySet()) {
            GestionThreadMission execution = entree.getValue();
            if (!execution.estTerminee()) {
                continue;
            }
            try {
                execution.attendreFin(0, TimeUnit.MILLISECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                LOGGER.log(Level.SEVERE, "Vérification de la mission interrompue.", exception);
                return;
            } catch (ExecutionException exception) {
                if (erreursSignalees.add(entree.getKey())) {
                    LOGGER.log(Level.SEVERE,
                            "La simulation ou l'enregistrement du rapport a échoué pour "
                                    + entree.getKey().getNom() + ".",
                            exception.getCause());
                }
            } catch (TimeoutException exception) {
                LOGGER.log(Level.SEVERE, "La mission a été signalée terminée avant son résultat.",
                        exception);
            }
        }
    }

    private void enregistrerRapportAutomatiquement(Mission mission) {
        try {
            rapports.enregistrer(new RapportMission(mission));
            LOGGER.info("Rapport enregistré automatiquement : " + mission.getNom() + ".");
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Impossible d'enregistrer le rapport de "
                    + mission.getNom() + ".", exception);
            throw exception;
        }
    }

    @Override
    public void close() {
        if (executor.isShutdown()) {
            return;
        }
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Les simulations ne se sont pas arrêtées.");
                }
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        } finally {
            rapports.close();
        }
    }
}
