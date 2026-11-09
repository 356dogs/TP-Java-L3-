package fr.uphf.lamiffdu59;

import java.time.LocalDate;
import java.util.ArrayList;

public class Mission {
    private String nom;
    private CorpsCeleste corpCeleste;
    private LocalDate date;
    private int budget;
    private DirecteurMission directeurMission;
    private ArrayList<Engins> ListeVehiculesMission;
    private ArrayList<Zone> ListeZonesMission;
    private String etat;
    private Boolean missionReussie; // 70% de taux de decouverte des zones du corps celeste

    private static int compteurMissionsEnCours = 0;

    public Mission(String nom, CorpsCeleste corpCeleste, LocalDate date, int budget, DirecteurMission directeurMission) {
        this.nom = nom;
        this.corpCeleste = corpCeleste;
        this.date = date;
        this.budget = budget;
        this.directeurMission = directeurMission;
        this.ListeVehiculesMission = new ArrayList<>();
        this.ListeZonesMission = new ArrayList<>();
        this.etat = "En cours";
        this.missionReussie = false;
        compteurMissionsEnCours++;
    }









}
