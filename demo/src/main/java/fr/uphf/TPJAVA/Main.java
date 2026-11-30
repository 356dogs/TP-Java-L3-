package fr.uphf.TPJAVA;

import java.time.LocalDate;
import java.util.logging.Logger;

import fr.uphf.TPJAVA.GestionMission.Mission;
import fr.uphf.TPJAVA.GestionMission.SimulationMission;

public class Main {
    public static void main(String[] args) {
        Logger LOGGER = Logger.getLogger(Main.class.getName());
        
        CorpsCeleste astre = new CorpsCeleste("Asterion", false);
        Mission mission = new Mission(
                "Exploration d'Asterion",
                astre,
                LocalDate.now(),
                1000,
                new DirecteurMission(1, "Martin", "Alex", "0000000000", 10, 20, 0 ));

        astre.ajouterZone(new Zone("plaine", 10));
        
        mission.ajouterVehicule(new Rovers(1, "Rover-1", "operationel"));
        mission.ajouterVehicule(new Drones(2, "Drone-1", "operationel"));
        mission.ajouterZone(new Zone("plaine", 10));
        mission.ajouterZone(new Zone("cratère", 15));
        mission.ajouterZone(new Zone("glace", 20));

        boolean reussie = new SimulationMission(mission).lancerSimulation();
        LOGGER.info("Mission " + (reussie ? "réussie" : "échouée"));
        LOGGER.info("Points récoltés : " + mission.getPointsRecoltes());
        LOGGER.info("Échantillons : " + mission.getEchantillonsRecoltes());
        LOGGER.info("Durabilité rover : " + mission.getListeVehiculesMission().get(0).getDurabiliteRestante());
        LOGGER.info("Planète cartographiée : " + astre.getPourcentageExplore() + "%");
    }    
}
