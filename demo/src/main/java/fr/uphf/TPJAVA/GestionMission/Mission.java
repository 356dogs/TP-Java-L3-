package fr.uphf.TPJAVA.GestionMission;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import fr.uphf.TPJAVA.Cadet;
import fr.uphf.TPJAVA.CorpsCeleste;
import fr.uphf.TPJAVA.DirecteurMission;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Operateur;
import fr.uphf.TPJAVA.Zone;

public class Mission {
    private String nom;
    private CorpsCeleste corpCeleste;
    private LocalDate date;

    private int budget;

    //Personnel
    private DirecteurMission directeurMission;
    private Operateur operateurMission;
    private ArrayList<Cadet> listeCadetMission = new ArrayList<>();

    private ArrayList<Engins> ListeVehiculesMission;
    private ArrayList<Zone> ListeZonesMission;
    private String etat;
    private int pointsRecoltes;
    private final List<String> echantillonsRecoltes = new ArrayList<>();
    private boolean terminee;
    private boolean reussie;
    private int pointsRecolte = 0; // compteur de points de science récolté lors de la mission.

    private static int compteurMissionsEnCours = 0;

    public Mission(String nom, CorpsCeleste corpCeleste, LocalDate date, int budget, DirecteurMission directeurMission) {
        this.nom = nom;
        this.corpCeleste = corpCeleste;
        this.date = date;
        this.budget = budget;
        this.directeurMission = directeurMission;
        this.ListeVehiculesMission = new ArrayList<Engins>();
        this.ListeZonesMission = new ArrayList<Zone>();
        this.etat = "En cours";
        this.reussie = false;
        compteurMissionsEnCours++;
    }

    public ArrayList<Zone> getListeZone()
    {return this.ListeZonesMission;}


    public List<Engins> getListeVehiculesMission() {
        return Collections.unmodifiableList(ListeVehiculesMission);
    }

    public void ajouterVehicule(Engins vehicule) {
        ListeVehiculesMission.add(Objects.requireNonNull(vehicule, "Le véhicule ne peut pas être null."));
    }

    public void ajouterZone(Zone zone) {
        ListeZonesMission.add(Objects.requireNonNull(zone, "La zone ne peut pas être null."));
    }

    public int getPointsRecoltes() {return pointsRecoltes;}
    public void addPointsRecoltes(int points){this.pointsRecolte += points;}

    public void setTerminee(boolean terminee){this.terminee = terminee;}
    public boolean isTerminee() {return terminee;}

    public boolean isReussie() {return this.reussie;}
	public void setReussie(boolean reussie) {this.reussie = reussie;}

    //todo override toString() pour afficher les détails de la mission planifié

    








}
