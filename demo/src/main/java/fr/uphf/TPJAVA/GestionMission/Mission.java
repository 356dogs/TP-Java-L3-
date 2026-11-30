package fr.uphf.TPJAVA.GestionMission;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import fr.uphf.TPJAVA.Cadet;
import fr.uphf.TPJAVA.CorpsCeleste;
import fr.uphf.TPJAVA.DirecteurMission;
import fr.uphf.TPJAVA.Drones;
import fr.uphf.TPJAVA.Echantillon;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Operateur;
import fr.uphf.TPJAVA.Zone;

public class Mission {
    private final String nom;
    private final LocalDate date;
    private final int budget;
    private DirecteurMission directeurMission;
    private final List<Operateur> operateurs = new ArrayList<>();
    private final List<Cadet> cadets = new ArrayList<>();
    private final CorpsCeleste corpsCeleste;
    private final List<Engins> vehicules = new ArrayList<>();
    private final List<Zone> zonesObjectifs = new ArrayList<>();
    private final List<Echantillon> echantillonsRecoltes = new ArrayList<>();
    private volatile boolean terminee;
    private volatile boolean reussie;
    private int pointsRecoltes;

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
        this.zonesObjectifs = zone.getCorpsCeleste().afficherSelectionnerZones();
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

    public synchronized List<Engins> getListeVehiculesMission() {
        return Collections.unmodifiableList(new ArrayList<>(vehicules));
    }

    public synchronized List<Zone> getListeZone() {
        return Collections.unmodifiableList(new ArrayList<>(zonesObjectifs));
    }

    public synchronized List<Operateur> getListeOperateurs() {
        return Collections.unmodifiableList(new ArrayList<>(operateurs));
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
        pointsRecoltes += value.getInteret();
    }

    public synchronized int getNombreZonesExplorees() {
        return (int) zonesObjectifs.stream().filter(this::zoneExploree).count();
    }

    public synchronized int getPointsRecoltes() {
        return pointsRecoltes;
    }

    public synchronized int getInteretScientifiqueTotal() {
        return zonesObjectifs.stream().filter(this::zoneExploree).mapToInt(Zone::getInteret).sum();
    }

    private boolean zoneExploree(Zone zone) {
        return zone.aEteCartographie() || zone.estLootee();
    }

    public synchronized boolean aUnVehiculeOperationel() {
        return vehicules.stream().anyMatch(Engins::estOperationel);
    }

    public void setTerminee(boolean terminee) {
        this.terminee = terminee;
    }

    public boolean isTerminee() {
        return terminee;
    }

    public boolean isReussie() {
        return reussie;
    }

    public void setReussie(boolean reussie) {
        this.reussie = reussie;
    }
}
