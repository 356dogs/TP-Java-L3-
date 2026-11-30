package fr.uphf.TPJAVA.GestionMission;

import java.util.List;
import java.util.Objects;
import java.util.Random;

import fr.uphf.TPJAVA.Echantillon;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Parametre;
import fr.uphf.TPJAVA.Zone;

public class SimulationMission {
    private static final int TAUX_EXPLORATION_POURCENT = 80;
    private final Mission mission;
    private final Random aleatoire;

    public SimulationMission(Mission mission) {
        this.mission = Objects.requireNonNull(mission, "La mission ne peut pas être null.");
        this.aleatoire = new Random(Parametre.getGraine());
    }

    public boolean lancerSimulation() {
        if (mission.isTerminee()) {
            throw new IllegalStateException("Cette mission a déjà été terminée.");
        }
        List<Zone> zones = mission.getListeZone();
        List<Engins> vehicules = mission.getListeVehiculesMission();
        if (zones.isEmpty() || vehicules.isEmpty()) {
            throw new IllegalStateException("La mission doit avoir des zones et des véhicules.");
        }

        long dureeMillis = Math.max(1,
                (long) zones.size() * Parametre.getTempsParZoneMillis() / vehicules.size());
        try {
            Thread.sleep(dureeMillis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("La simulation a été interrompue.", exception);
        }

        for (Zone zone : zones) {
            if (Thread.currentThread().isInterrupted()) {
                throw new IllegalStateException("La simulation a été interrompue.");
            }
            if (aleatoire.nextInt(100) >= TAUX_EXPLORATION_POURCENT) {
                continue;
            }
            Engins vehicule = choisirVehiculeDisponible(vehicules);
            if (vehicule == null) {
                continue;
            }
            Echantillon echantillon = vehicule.explorerZone(zone).orElse(null);
            if (echantillon != null) {
                mission.ajouterEchantillonRecolte(echantillon);
            }
        }

        for (Engins vehicule : vehicules) {
            if (aleatoire.nextInt(100) < Parametre.getChanceEchecCritique()) {
                vehicule.mettreEnPanne();
            }
        }

        mission.getCorpsCeleste().mettreAJourPourcentageVisite();
        int zonesExplorees = mission.getNombreZonesExplorees();
        boolean reussie = zonesExplorees * 100 >= zones.size() * 70;
        mission.setReussie(reussie);
        mission.setTerminee(true);
        return reussie;
    }

    private Engins choisirVehiculeDisponible(List<Engins> vehicules) {
        int depart = aleatoire.nextInt(vehicules.size());
        for (int i = 0; i < vehicules.size(); i++) {
            Engins vehicule = vehicules.get((depart + i) % vehicules.size());
            if (vehicule.estOperationel()) {
                return vehicule;
            }
        }
        return null;
    }
}
