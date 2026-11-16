package fr.uphf.TPJAVA.GestionMission;

class SimulationMission {
    private static int compteurMission = 0;
    private static int compteurMissionLancee = 0;
    
    private int id;
    private Mission mission;

    public SimulationMission(Mission mission) {
        this.id = compteurMission;
        SimulationMission.compteurMission++;
        this.mission = mission;
    }

    







}