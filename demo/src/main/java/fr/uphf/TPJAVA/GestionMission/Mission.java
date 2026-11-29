package fr.uphf.TPJAVA.GestionMission;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import fr.uphf.TPJAVA.Cadet;
import fr.uphf.TPJAVA.CorpsCeleste;
import fr.uphf.TPJAVA.DirecteurMission;
import fr.uphf.TPJAVA.Echantillon;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Operateur;
import fr.uphf.TPJAVA.Zone;

public class Mission {
    String nom;
    LocalDate date;
    int budget;

    // Personnel
    private DirecteurMission directeurMission;
    private Operateur operateurMission;
    private ArrayList<Cadet> listeCadetMission = new ArrayList<>();

    // Parmetres de mission.
    private CorpsCeleste corpCeleste;
    private ArrayList<Engins> ListeVehiculesMission;
    private ArrayList<Zone> ListeZonesMission;
    private String etat;
    private List<Echantillon> echantillonsRecoltes = new ArrayList<>();
    private double dureeEtapeMission; //durée de la mission
    private boolean terminee = false;
    private boolean reussie = false;
    private int pointsRecolte = 0;
    // compteur de points de science récolté lors de la mission.
    
    private static int compteurMissionsEnCours = 0;

    public Mission(String nom, CorpsCeleste corpCeleste, LocalDate date, int budget, DirecteurMission directeurMission) {
        this.nom = nom;
        this.corpCeleste = Objects.requireNonNull(corpCeleste, "Le corps céleste ne peut pas être null.");
        this.date = date;
        this.budget = budget;
        this.directeurMission = directeurMission;
        this.ListeVehiculesMission = new ArrayList<Engins>();
        this.ListeZonesMission = new ArrayList<Zone>();
        this.etat = "Planifié pour le " + date + ".";
        compteurMissionsEnCours++;

        //calcul de la durée de la mission
    }

    public List<Zone> getListeZone() {
        return Collections.unmodifiableList(ListeZonesMission);
    }

    public ArrayList<Engins> getListeVehiculesMission() {
        return this.ListeVehiculesMission;
    }

    public void ajouterVehicule(Engins vehicule) {
        ListeVehiculesMission.add(Objects.requireNonNull(vehicule, "Le véhicule ne peut pas être null."));
    }

    public void ajouterZone(Zone zone) {
        Zone zoneValidee = Objects.requireNonNull(zone, "La zone ne peut pas être null.");
        if (!ListeZonesMission.contains(zoneValidee)) {
            ListeZonesMission.add(zoneValidee);
            corpCeleste.ajouterZone(zoneValidee);
        }
    }

    public boolean aUnVehiculeOperationel() {
        return ListeVehiculesMission.stream().anyMatch(Engins::estOperationel);
    }

    public int getPointsRecoltes() {
        return this.pointsRecolte;
    }

    public void addPointsRecoltes(int points) {
        this.pointsRecolte += points;
    }

    public List<Echantillon> getEchantillonsRecoltes() {
        return Collections.unmodifiableList(echantillonsRecoltes);
    }

    public void ajouterEchantillonRecolte(Echantillon echantillon) {
        Echantillon echantillonValide = Objects.requireNonNull(echantillon, "L'échantillon ne peut pas être null.");
        echantillonsRecoltes.add(echantillonValide);
        addPointsRecoltes(echantillonValide.getInteret());
    }

    public void setTerminee(boolean terminee) {
        this.terminee = terminee;
    }

    public boolean isTerminee() {
        return terminee;
    }

    public boolean isReussie() {
        return this.reussie;
    }

    public void setReussie(boolean reussie) {
        this.reussie = reussie;
    }

    public CorpsCeleste getCorpsCeleste() {
        return this.corpCeleste;
    }


    //todo override toString() pour afficher les détails de la mission planifié

}
