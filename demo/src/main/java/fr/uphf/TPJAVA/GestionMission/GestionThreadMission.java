package fr.uphf.TPJAVA.GestionMission;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import fr.uphf.TPJAVA.Parametre;
import fr.uphf.TPJAVA.GestionMission.GestionThreadMission.StatutMission;

//Façade de planification, simulation asynchrone et accès aux rapports.
public final class GestionThreadMission implements AutoCloseable {
    private Object verrou = new Object();

    private int compteurMission = 0; 

    private synchronized void incrementerCompteurMission(){this.compteurMission++;}
    private synchronized int getCompteurMission(){return this.compteurMission;}

    


    public void planifierMission(Mission mission) {
        if(mission.verifierValiditeMission())
        synchronized (verrou) {
            verifierOuvert();
            if (missions.containsKey(mission)) {
                throw new IllegalArgumentException("Cette mission est déjà connue du gestionnaire.");
            }
            if (mission.isTerminee()) {
                throw new IllegalArgumentException("Une mission terminée ne peut pas être planifiée.");
            }
            missions.put(mission, new SuiviMission());
        }
    }















    private final Map<Mission, SuiviMission> missions = new LinkedHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(
            Parametre.getLimiteMissionsEnCours());
    
    private volatile boolean ferme;

    public GestionThreadMission() {
        this(new RapportMissionRepository());
    }

    GestionThreadMission(RapportMissionRepository rapports) {
        this.rapports = Objects.requireNonNull(rapports, "Le dépôt ne peut pas être null.");
    }

    

    /**
     * Lance la mission planifiée la plus proche si une place d'exécution est disponible.
     */
    public Optional<Mission> lancerMissionSuivante() {
        synchronized (verrou) {
            verifierOuvert();
            if (nombreMissionsEnCours() >= Parametre.getLimiteMissionsEnCours()) {
                return Optional.empty();
            }
            Optional<Mission> prochaine = missions.entrySet().stream()
                    .filter(entree -> entree.getValue().statut == StatutMission.PLANIFIEE)
                    .map(Map.Entry::getKey)
                    .filter(this::ressourcesDisponibles)
                    .min(Comparator.comparing(Mission::getDate));
            if (!prochaine.isPresent()) {
                return Optional.empty();
            }
            Mission mission = prochaine.get();
            SuiviMission suivi = missions.get(mission);
            suivi.statut = StatutMission.EN_COURS;
            FutureTask<RapportMission> tache = new FutureTask<>(() -> executerMission(mission, suivi));
            suivi.tache = tache;
            try {
                executor.execute(tache);
            } catch (RuntimeException exception) {
                suivi.statut = StatutMission.PLANIFIEE;
                suivi.tache = null;
                throw exception;
            }
            return Optional.of(mission);
        }
    }

    public int lancerMissionsDisponibles() {
        int lancees = 0;
        while (lancerMissionSuivante().isPresent()) {
            lancees++;
        }
        return lancees;
    }

    public List<Mission> getMissionsEnCours() {
        synchronized (verrou) {
            List<Mission> enCours = new ArrayList<>();
            for (Map.Entry<Mission, SuiviMission> entree : missions.entrySet()) {
                if (entree.getValue().statut == StatutMission.EN_COURS) {
                    enCours.add(entree.getKey());
                }
            }
            enCours.sort(Comparator.comparing(Mission::getDate));
            return enCours;
        }
    }

    public List<EtatMission> getEtatMissions() {
        synchronized (verrou) {
            List<EtatMission> etats = new ArrayList<>();
            for (Map.Entry<Mission, SuiviMission> entree : missions.entrySet()) {
                etats.add(new EtatMission(entree.getKey(), entree.getValue().statut,
                        entree.getValue().erreur));
            }
            etats.sort(Comparator.comparing(
                    (EtatMission etat) -> etat.mission().getDate()));
            return etats;
        }
    }

    public StatutMission getStatut(Mission mission) {
        synchronized (verrou) {
            return suiviPour(mission).statut;
        }
    }

    public List<RapportMission> getRapports() {
        verifierOuvert();
        return rapports.trouverTous();
    }

    public List<RapportMission> getRapports(String corpsCeleste) {
        verifierOuvert();
        return rapports.trouverParCorpsCeleste(corpsCeleste);
    }

    public RapportMission attendreRapport(Mission mission, long delai, TimeUnit unite)
            throws InterruptedException, ExecutionException, TimeoutException {
        Objects.requireNonNull(unite, "L'unité de temps ne peut pas être null.");
        FutureTask<RapportMission> tache;
        synchronized (verrou) {
            tache = suiviPour(mission).tache;
            if (tache == null) {
                throw new IllegalStateException("La mission n'a pas encore été lancée.");
            }
        }
        return tache.get(delai, unite);
    }

    private RapportMission executerMission(Mission mission, SuiviMission suivi) {
        try {
            new SimulationMission(mission).lancerSimulation();
            RapportMission rapport = rapports.enregistrer(new RapportMission(mission));
            synchronized (verrou) {
                suivi.statut = StatutMission.TERMINEE;
            }
            return rapport;
        } catch (RuntimeException exception) {
            synchronized (verrou) {
                suivi.statut = StatutMission.ECHEC;
                suivi.erreur = exception.getMessage();
            }
            throw exception;
        }
    }

    private int nombreMissionsEnCours() {
        int nombre = 0;
        for (SuiviMission suivi : missions.values()) {
            if (suivi.statut == StatutMission.EN_COURS) {
                nombre++;
            }
        }
        return nombre;
    }

    private boolean ressourcesDisponibles(Mission mission) {
        for (Map.Entry<Mission, SuiviMission> entree : missions.entrySet()) {
            if (entree.getValue().statut != StatutMission.EN_COURS) {
                continue;
            }
            Mission active = entree.getKey();
            if (intersecte(mission.getListeOperateurs(), active.getListeOperateurs())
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

    private SuiviMission suiviPour(Mission mission) {
        SuiviMission suivi = missions.get(Objects.requireNonNull(mission, "La mission ne peut pas être null."));
        if (suivi == null) {
            throw new IllegalArgumentException("Cette mission n'est pas gérée par la façade.");
        }
        return suivi;
    }

    @Override
    public void close() {
        synchronized (verrou) {
            if (ferme) {
                return;
            }
            ferme = true;
        }
        executor.shutdown();
        boolean interrompu = false;
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Le pool de simulation ne s'est pas arrêté.");
                }
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            interrompu = true;
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Le pool de simulation ne s'est pas arrêté.");
                }
            } catch (InterruptedException secondInterruption) {
                interrompu = true;
            }
        } finally {
            rapports.close();
            if (interrompu) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public enum StatutMission {
        PLANIFIEE,
        EN_COURS,
        TERMINEE,
        ECHEC
    }

    public record EtatMission(Mission mission, StatutMission statut, String erreur) {
    }

    /*
    private static final class SuiviMission {
        private StatutMission statut = StatutMission.PLANIFIEE;
        private String erreur;
        private FutureTask<RapportMission> tache;
    }
        */
}
