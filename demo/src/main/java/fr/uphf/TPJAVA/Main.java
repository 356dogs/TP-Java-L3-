package fr.uphf.TPJAVA;

import java.time.LocalDate;

import fr.uphf.TPJAVA.GestionMission.Mission;
import fr.uphf.TPJAVA.GestionMission.SimulationMission;

public class Main {
    public static void main(String[] args) {
        CorpsCeleste astre = new CorpsCeleste("Asterion", false);
        Mission mission = new Mission(
                "Exploration d'Asterion",
                astre,
                LocalDate.now(),
                1000,
                new DirecteurMission(1, "Martin", "Alex", "0000000000", 10, 20));

        mission.ajouterVehicule(new Rovers(1, "Rover-1", "operationel", null));
        mission.ajouterVehicule(new Drones(2, "Drone-1", "operationel"));
        mission.ajouterZone(new Zone("plaine", 10));
        mission.ajouterZone(new Zone("cratère", 15));
        mission.ajouterZone(new Zone("glace", 20));

        boolean reussie = new SimulationMission(mission).lancerSimulation();
        System.out.println("Mission " + (reussie ? "réussie" : "échouée"));
        System.out.println("Points récoltés : " + mission.getPointsRecoltes());
        System.out.println("Échantillons : " + mission.getEchantillonsRecoltes());
        System.out.println("Durabilité rover : " + mission.getListeVehiculesMission().get(0).getDurabiliteRestante());
        System.out.println("Planète cartographiée : " + astre.getPourcentageExplore() + "%");
    }
}
