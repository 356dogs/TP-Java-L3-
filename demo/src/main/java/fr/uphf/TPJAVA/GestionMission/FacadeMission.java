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
import java.util.Scanner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import fr.uphf.TPJAVA.Cadet;
import fr.uphf.TPJAVA.CorpsCeleste;
import fr.uphf.TPJAVA.DirecteurMission;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Inventaire;
import fr.uphf.TPJAVA.Operateur;
import fr.uphf.TPJAVA.Parametre;
import fr.uphf.TPJAVA.Zone;

public final class FacadeMission implements AutoCloseable {
    private static final Logger LOGGER = Logger.getLogger(FacadeMission.class.getName());

    private final Scanner scanner;
    private final List<CorpsCeleste> corpsCelestes;
    private final List<Mission> missions = new ArrayList<>();
    private final Map<Mission, GestionThreadMission> executions = new LinkedHashMap<>();
    private final Set<Mission> erreursSignalees =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private final ExecutorService executor = Executors.newFixedThreadPool(
            Parametre.getLimiteMissionsEnCours());
    private final RapportMissionRepository rapports = new RapportMissionRepository();
    private boolean ferme;

    public FacadeMission(Scanner scanner, List<CorpsCeleste> corpsCelestes) {
        this.scanner = Objects.requireNonNull(scanner, "Le scanner ne peut pas être null.");
        this.corpsCelestes = new ArrayList<>(
                Objects.requireNonNull(corpsCelestes, "La liste des corps ne peut pas être null."));
    }

    public synchronized void ajouterCorpsCeleste(CorpsCeleste corpsCeleste) {
        CorpsCeleste corps = Objects.requireNonNull(corpsCeleste,
                "Le corps céleste ne peut pas être null.");
        if (!corpsCelestes.contains(corps)) {
            corpsCelestes.add(corps);
        }
    }

    public synchronized void ajouterMission(Mission mission) {
        Mission nouvelleMission = Objects.requireNonNull(mission,
                "La mission ne peut pas être null.");
        if (!missions.contains(nouvelleMission)) {
            missions.add(nouvelleMission);
        }
    }

    public void hub() {
        while (!ferme && scanner.hasNextLine()) {
            afficherMenu();
            int choix = lireEntier("Votre choix : ");
            try {
                switch (choix) {
                    case 4:
                        creerMission();
                        break;
                    case 5:
                        planifierMission();
                        break;
                    case 6:
                        lancerProchaineMission();
                        break;
                    case 7:
                        afficherProgression();
                        break;
                    case 0:
                        return;
                    default:
                        LOGGER.warning("Choisissez une action de gestion de mission (4 à 7) ou 0 pour revenir.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                LOGGER.warning("Action impossible : " + exception.getMessage());
            }
        }
    }

    private void afficherMenu() {
        LOGGER.info("==========================================");
        LOGGER.info("         GESTION DES MISSIONS");
        LOGGER.info("==========================================");
        LOGGER.info("4. Créer une mission");
        LOGGER.info("5. Planifier une mission");
        LOGGER.info("6. Lancer la prochaine mission");
        LOGGER.info("7. Consulter la progression des missions en cours");
        LOGGER.info("Les rapports sont enregistrés automatiquement à la fin d'une mission.");
        LOGGER.info("0. Revenir");
        LOGGER.info("==========================================");
    }

    private void creerMission() {
        CorpsCeleste corps = choisir("corps céleste", corpsCelestes, CorpsCeleste::getNom);
        DirecteurMission directeur = choisir("directeur", Inventaire.directeurs,
                personne -> personne.getPrenom() + " " + personne.getNom()
                        + " (id " + personne.getId() + ")");
        String nom = lireTexte("Nom de la mission : ");
        int budget = lireEntier("Budget : ");
        if (budget < 0) {
            throw new IllegalArgumentException("Le budget ne peut pas être négatif.");
        }

        Mission mission = new Mission(nom, corps, LocalDate.now(), budget, directeur);

        Cadet cadet = choisir("cadet", Inventaire.cadets,
                personne -> personne.getPrenom() + " " + personne.getNom()
                        + " (id " + personne.getId() + ")");
        mission.ajouterCadet(cadet);

        int nombreEquipages = lireEntier("Nombre d'engins et d'opérateurs (au moins 1) : ");
        if (nombreEquipages < 1) {
            throw new IllegalArgumentException("Une mission doit avoir au moins un opérateur et un engin.");
        }
        List<Operateur> operateursDisponibles = new ArrayList<>(Inventaire.operateurs);
        List<Engins> enginsDisponibles = Inventaire.engins.stream()
                .filter(Engins::estOperationel)
                .collect(Collectors.toList());
        if (nombreEquipages > operateursDisponibles.size()
                || nombreEquipages > enginsDisponibles.size()) {
            throw new IllegalStateException(
                    "Il n'y a pas assez d'opérateurs ou d'engins opérationnels disponibles.");
        }
        for (int i = 0; i < nombreEquipages; i++) {
            Operateur operateur = choisir("opérateur", operateursDisponibles,
                    personne -> personne.getPrenom() + " " + personne.getNom()
                            + " (id " + personne.getId() + ")");
            Engins engin = choisir("engin opérationnel", enginsDisponibles,
                    value -> value.getNom() + " (id " + value.getID() + ")");
            mission.ajouterOperateur(operateur);
            mission.ajouterVehicule(engin);
            operateursDisponibles.remove(operateur);
            enginsDisponibles.remove(engin);
        }

        Zone zone = choisir("zone objectif", corps.getCarte(),
                value -> "Zone " + value.getId() + " | " + value.getTerrain());
        mission.ajouterZone(zone);
        missions.add(mission);
        LOGGER.info("Mission créée en phase de conception : " + mission.getNom() + ".");
    }

    private void planifierMission() {
        Mission mission = choisir("mission", missions, Mission::getNom);
        if (mission.getEtatMission() != Mission.StatutMission.EN_CONCEPTION
                || !mission.setStatutPLANIFIEE()) {
            throw new IllegalStateException("La mission n'est pas valide ou n'est pas en conception.");
        }
        LOGGER.info("Mission planifiée : " + mission.getNom() + ".");
    }

    private void lancerProchaineMission() {
        long enCours = executions.values().stream().filter(GestionThreadMission::estEnCours).count();
        if (enCours >= Parametre.getLimiteMissionsEnCours()) {
            throw new IllegalStateException("Le nombre maximal de missions en cours est atteint.");
        }

        Mission mission = missions.stream()
                .filter(candidate -> candidate.getEtatMission() == Mission.StatutMission.PLANIFIEE)
                .filter(this::ressourcesDisponibles)
                .min(Comparator.comparing(Mission::getDate))
                .orElseThrow(() -> new IllegalStateException("Aucune mission planifiée disponible."));

        GestionThreadMission execution = new GestionThreadMission(mission, executor,
                this::enregistrerRapportAutomatiquement);
        if (!execution.lancerMission()) {
            throw new IllegalStateException("La mission n'a pas pu démarrer.");
        }
        executions.put(mission, execution);
        LOGGER.info("Mission lancée en arrière-plan : " + mission.getNom() + ".");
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

    private void afficherProgression() {
        signalerErreursDeSimulation();
        List<Mission> enCours = missions.stream()
                .filter(mission -> mission.getEtatMission() == Mission.StatutMission.EN_COURS)
                .collect(Collectors.toList());
        if (enCours.isEmpty()) {
            LOGGER.info("Aucune mission en cours.");
            return;
        }
        for (Mission mission : enCours) {
            GestionThreadMission execution = executions.get(mission);
            LOGGER.info(mission.getNom() + " : " + execution.getProgressionPourcentage()
                    + "% exploré.");
        }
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

    private <T> T choisir(String libelle, List<T> choix,
            java.util.function.Function<T, String> affichage) {
        if (choix.isEmpty()) {
            throw new IllegalStateException("Aucun élément disponible pour : " + libelle + ".");
        }
        for (int i = 0; i < choix.size(); i++) {
            LOGGER.info((i + 1) + ". " + affichage.apply(choix.get(i)));
        }
        int index = lireEntier("Sélectionner " + libelle + " : ") - 1;
        if (index < 0 || index >= choix.size()) {
            throw new IllegalArgumentException("Sélection invalide.");
        }
        return choix.get(index);
    }

    private int lireEntier(String invite) {
        while (true) {
            LOGGER.info(invite);
            if (!scanner.hasNextLine()) {
                ferme = true;
                throw new IllegalStateException("Saisie interrompue.");
            }
            String valeur = scanner.nextLine().trim();
            if (valeur.isEmpty()) {
                LOGGER.warning("La saisie ne peut pas être vide.");
                continue;
            }
            try {
                return Integer.parseInt(valeur);
            } catch (NumberFormatException exception) {
                LOGGER.warning("Veuillez saisir un nombre entier.");
            }
        }
    }

    private String lireTexte(String invite) {
        LOGGER.info(invite);
        if (!scanner.hasNextLine()) {
            ferme = true;
            throw new IllegalStateException("Saisie interrompue.");
        }
        String valeur = scanner.nextLine().trim();
        if (valeur.isEmpty()) {
            throw new IllegalArgumentException("La saisie ne peut pas être vide.");
        }
        return valeur;
    }

    @Override
    public void close() {
        if (ferme && executor.isShutdown()) {
            return;
        }
        ferme = true;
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
