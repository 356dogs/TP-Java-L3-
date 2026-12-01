package fr.uphf.TPJAVA;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import fr.uphf.TPJAVA.GestionMission.FacadeMission;
import fr.uphf.TPJAVA.GestionMission.Mission;
import fr.uphf.TPJAVA.GestionMission.RapportMission;

public final class Main {
    private static final String[] PLANETES = {
        "Asterion", "Novara", "Elyria", "Orphée", "Vesper"
    };
    private static final String[] TERRAINS = {
        "plaine", "cratère", "falaise", "glace"
    };
    private static final int NOMBRE_ZONES = 5;

    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%5$s%n");
        Logger logger = Logger.getLogger(Main.class.getName());
        Random aleatoire = new Random();

        try (FacadeMission facade = new FacadeMission()) {
            afficherRapports(facade.chargerRapports(), logger);

            CorpsCeleste planete = new CorpsCeleste(
                    choisir(PLANETES, aleatoire), aleatoire.nextBoolean());
            for (int i = 0; i < NOMBRE_ZONES; i++) {
                String terrain = choisir(TERRAINS, aleatoire);
                int interet = 5 + aleatoire.nextInt(26);
                planete.ajouterZone(new Zone(terrain, interet));
            }

            Cadet cadet = new Cadet(1, aleatoire);
            Operateur operateur = new Operateur(2, aleatoire);
            DirecteurMission directeur = new DirecteurMission(3, aleatoire, 500);
            Rovers rover = new Rovers(1, "Rover-" + (1 + aleatoire.nextInt(99)), "operationel");

            String nomMission = "Exploration-" + (1000 + aleatoire.nextInt(9000));
            Mission mission = facade.creerMission(
                    nomMission, planete, LocalDate.now(), 500, directeur);
            mission.ajouterCadet(cadet);
            mission.ajouterOperateur(operateur);
            mission.ajouterVehicule(rover);
            for (Zone zone : planete.getCarte()) {
                mission.ajouterZone(zone);
            }

            logger.info("Mission préparée : " + mission.getNom()
                    + " | date : " + mission.getDate()
                    + " | budget : " + mission.getBudget());
            logger.info("Planète : " + planete.getNom()
                    + " | atmosphère : " + (planete.aUneAtmosphere() ? "oui" : "non"));
            logger.info("Directeur : " + decrire(directeur));
            logger.info("Cadet : " + decrire(cadet));
            logger.info("Opérateur : " + decrire(operateur));
            logger.info("Véhicule : " + rover.getNom());
            logger.info("Zones prévues :");
            for (Zone zone : mission.getListeZone()) {
                logger.info("  Zone " + zone.getId() + " | terrain : " + zone.getTerrain()
                        + " | intérêt scientifique : " + zone.getInteret());
            }

            facade.planifierMission(mission);
            facade.lancerMission(mission);

            try {
                boolean reussie = facade.attendreFin(mission);
                logger.info("Simulation terminée : " + (reussie ? "réussite" : "échec"));
                logger.info("Résultats : " + mission.getNombreZonesExplorees()
                        + "/" + mission.getListeZone().size() + " zones explorées | "
                        + mission.getEchantillonsRecoltes().size() + " échantillons | "
                        + mission.getInteretScientifiqueTotal() + " points d'intérêt.");
                afficherRapportSauvegarde(facade.chargerRapports(), nomMission, logger);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                logger.log(Level.SEVERE, "Attente de la simulation interrompue.", exception);
            } catch (ExecutionException exception) {
                logger.log(Level.SEVERE, "La simulation ou la sauvegarde du rapport a échoué.",
                        exception.getCause());
            }
        } catch (RuntimeException exception) {
            logger.log(Level.SEVERE, "Impossible d'exécuter la démonstration.", exception);
        }
    }

    private static String choisir(String[] choix, Random aleatoire) {
        return choix[aleatoire.nextInt(choix.length)];
    }

    private static String decrire(Personne personne) {
        return personne.getPrenom() + " " + personne.getNom()
                + " | téléphone : " + personne.getTelephone();
    }

    private static void afficherRapports(List<RapportMission> rapports, Logger logger) {
        if (rapports.isEmpty()) {
            logger.info("Aucun rapport antérieur enregistré.");
            return;
        }
        logger.info("Rapports antérieurs :");
        for (RapportMission rapport : rapports) {
            logger.info("  " + rapport.getDateRapport() + " | " + rapport);
        }
    }

    private static void afficherRapportSauvegarde(
            List<RapportMission> rapports, String nomMission, Logger logger) {
        rapports.stream()
                .filter(rapport -> rapport.getNomMission().equals(nomMission))
                .findFirst()
                .ifPresentOrElse(
                        rapport -> logger.info("Rapport sauvegardé : " + rapport),
                        () -> logger.warning("Le rapport de " + nomMission + " est introuvable."));
    }
}
