package fr.uphf.TPJAVA.GestionMission;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

import fr.uphf.TPJAVA.Cadet;
import fr.uphf.TPJAVA.CorpsCeleste;
import fr.uphf.TPJAVA.DirecteurMission;
import fr.uphf.TPJAVA.Drones;
import fr.uphf.TPJAVA.Echantillon;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Operateur;
import fr.uphf.TPJAVA.Zone;

// gére les données de la mission et son état (personnel et état de la mission)
public class Mission {
    private static final Logger LOGGER = Logger.getLogger(Mission.class.getName());

    public enum StatutMission {
        EN_CONCEPTION,
        PLANIFIEE,
        EN_COURS,
        REUSSIE,
        ECHEC
    }

    // Personnel
    private final String nom;
    private final LocalDate date;
    private final int budget;

    // Parmetres de mission.
    private DirecteurMission directeurMission;
    private ArrayList<Operateur> operateurs = new ArrayList<>();
    private ArrayList<Cadet> cadets = new ArrayList<>();
    private CorpsCeleste corpsCeleste;
    private ArrayList<Engins> vehicules = new ArrayList<>();
    private ArrayList<Zone> zonesObjectifs = new ArrayList<>();
    private ArrayList<Echantillon> echantillonsRecoltes = new ArrayList<>();
    private StatutMission statutMission = StatutMission.EN_CONCEPTION;

    private int pointsRecolte = 0;
    // compteur de points de science récolté lors de la mission.

    public Mission(String nom, CorpsCeleste corpsCeleste, LocalDate date, int budget) {
        this(nom, corpsCeleste, date, budget, null);
    }

    public Mission(String nom, CorpsCeleste corpsCeleste, LocalDate date, int budget, DirecteurMission directeurMission) {
        this.nom = Objects.requireNonNull(nom, "Le nom de la mission ne peut pas être null.");
        this.corpsCeleste = Objects.requireNonNull(corpsCeleste,"Le corps céleste ne peut pas être null.");
        this.date = Objects.requireNonNull(date, "La date ne peut pas être null."); if (budget < 0) {throw new IllegalArgumentException("Le budget ne peut pas être négatif.");}
        this.budget = budget;
        this.directeurMission = directeurMission;
    }

    public synchronized void ajouterDirecteur(DirecteurMission directeur) {
        this.directeurMission = Objects.requireNonNull(directeur,"Le directeur ne peut pas être null.");
    }

    public synchronized void ajouterOperateur(Operateur operateur) {
        Operateur value = Objects.requireNonNull(operateur, "L'opérateur ne peut pas être null.");
        if (!operateurs.contains(value)) {
            operateurs.add(value);
        }
    }

    public synchronized void ajouterCadet(Cadet cadet) {
        Cadet value = Objects.requireNonNull(cadet, "Le cadet ne peut pas être null.");
        if (!cadets.contains(value)) {
            cadets.add(value);
        }
    }

    public synchronized void ajouterVehicule(Engins vehicule) {
        Engins value = Objects.requireNonNull(vehicule, "Le véhicule ne peut pas être null.");
        if (!value.estOperationel()) {
            throw new IllegalArgumentException("Un véhicule en panne ne peut pas être affecté.");
        }
        if (!vehicules.contains(value)) {
            vehicules.add(value);
        }
    }

    public synchronized void ajouterZone(Zone zone) {
        this.zonesObjectifs.add(zone);
    }

    /**
     * Renvoie le pourcentage de zones objectifs qui ont été explorées.
     */
    public int getProgressionPourcentage() {
        if (this.zonesObjectifs.isEmpty()) {
            return 0;
        }
        long explorees = zonesObjectifs.stream().filter(zone -> zone.aEteLootee()).count();
        return (int) (explorees * 100 / zonesObjectifs.size());
    }

    public synchronized int getNombreZonesExplorees() {
        return (int) zonesObjectifs.stream().filter(zone -> zone.aEteLootee()).count();
    }

    public synchronized int getInteretScientifiqueTotal() {
        return zonesObjectifs.stream().filter(zone -> zone.aEteLootee()).mapToInt(Zone::getInteret).sum();
    }

    public boolean verifierValiditeMission() {
        try{

        if (directeurMission == null) {
            throw new IllegalStateException("La mission doit avoir un directeur.");
        }
        if (operateurs.isEmpty()) {
            throw new IllegalStateException("La mission doit avoir au moins un opérateur.");
        }
        if (cadets.isEmpty()) {
            throw new IllegalStateException("La mission doit avoir au moins un cadet.");
        }
        if (vehicules.isEmpty()) {
            throw new IllegalStateException("La mission doit avoir au moins un véhicule.");
        }
        if (zonesObjectifs.isEmpty()) {
            throw new IllegalStateException("La mission doit avoir au moins une zone objectif.");
        }
        for (Engins vehicule : vehicules) {
            if (!vehicule.estOperationel()) {
                throw new IllegalStateException("Un véhicule affecté est en panne.");
            }
            if (vehicule instanceof Drones && !corpsCeleste.aUneAtmosphere()) {
                throw new IllegalStateException("Un drone ne peut pas explorer un corps sans atmosphère.");
            }
        }
        if(this.vehicules.size() != this.operateurs.size())
        {throw new IllegalStateException("Il doit y avoir exactement un operateur assigner a chaque vehicule.");}
        }
        catch(Exception e)
        {
            System.out.println("Attention, la mission n'est pas prête a être lancé. (avertissement : "+ e);
            return false;
        }
        return true;
    }

    public String getNom() {
        return nom;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getBudget() {
        return budget;
    }

    public DirecteurMission getDirecteurMission() {
        return directeurMission;
    }

    public CorpsCeleste getCorpsCeleste() {
        return corpsCeleste;
    }

    public synchronized ArrayList<Engins> getListeVehiculesMission() {
        return new ArrayList<>(vehicules);
    }

    public synchronized ArrayList<Zone> getListeZone() {
        return new ArrayList<>(zonesObjectifs);
    }

    public synchronized ArrayList<Operateur> getListeOperateurs() {
        return this.operateurs;
    }

    public synchronized List<Cadet> getListeCadets() {
        return Collections.unmodifiableList(new ArrayList<>(cadets));
    }

    public synchronized List<Echantillon> getEchantillonsRecoltes() {
        return Collections.unmodifiableList(new ArrayList<>(echantillonsRecoltes));
    }

    public synchronized void ajouterEchantillonRecolte(Echantillon echantillon) {
        Echantillon value = Objects.requireNonNull(echantillon,
                "L'échantillon ne peut pas être null.");
        echantillonsRecoltes.add(value);
        this.pointsRecolte += value.getInteret();
    }

    public synchronized int getPointsRecolte() {
        return pointsRecolte;
    }

    public synchronized boolean aUnVehiculeOperationel() {
        return vehicules.stream().anyMatch(Engins::estOperationel);
    }

    // chemin d'état : EN_CONCEPTION -> PLANIFIEE -> EN_COURS -> ECHEC/REUSSIE
    public synchronized StatutMission getEtatMission() {
        return statutMission;
    }

    public synchronized boolean setStatutPLANIFIEE() {
        if (statutMission != StatutMission.EN_CONCEPTION || !verifierValiditeMission()) {
            return false;
        }
        statutMission = StatutMission.PLANIFIEE;
        return true;
    }

    public synchronized boolean setStatutEN_COURS() {
        if (statutMission != StatutMission.PLANIFIEE) {
            return false;
        }
        statutMission = StatutMission.EN_COURS;
        return true;
    }

    public synchronized boolean setStatutREUSSIE() {
        if (statutMission != StatutMission.EN_COURS) {
            return false;
        }
        statutMission = StatutMission.REUSSIE;
        return true;
    }

    public synchronized boolean setStatutECHEC() {
        if (statutMission != StatutMission.EN_COURS) {
            return false;
        }
        statutMission = StatutMission.ECHEC;
        return true;
    }

    public synchronized boolean isTerminee() {
        return statutMission == StatutMission.REUSSIE || statutMission == StatutMission.ECHEC;
    }

    public synchronized boolean isReussie() {
        return statutMission == StatutMission.REUSSIE;
    }
}
