package fr.uphf.TPJAVA.GestionMission;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fr.uphf.TPJAVA.Drones;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Parametre;
import fr.uphf.TPJAVA.Zone;

public class SimulationMission {
    private final Mission mission;
    private final Random aleatoire;
    private int echecsCritique;

    public SimulationMission(Mission mission) {
        this.mission = mission;
        this.aleatoire = new Random(Parametre.getGraine());
        this.echecsCritque = 0; 
    }

    public boolean lancerSimulation() {
        if (mission.isTerminee()) {
            throw new IllegalStateException("Cette mission a déjà été terminée.");
        }
        if (mission.getListeZone().isEmpty()) {
            throw new IllegalStateException("La mission doit contenir au moins une zone.");
        }

        for (Zone zone : mission.getListeZone()) {
            List<Engins> operationnels = vehiculesOperationnels();
            if (operationnels.isEmpty()) {
                return terminer(false);
            }

            Engins engin = operationnels.get(aleatoire.nextInt(operationnels.size()));
            int lancer = aleatoire.nextInt(100);
            int seuilCritique = Parametre.getChanceEchecCritique();
            int seuilMineur = seuilCritique + Parametre.getChanceEchecMineur();

            if (lancer < seuilCritique) {
                echecsCritiques++;
                engin.perdreDurabilite();
                if (aDepasseLeSeuilDEchec() || vehiculesOperationnels().isEmpty()) {
                    return terminer(false);
                }
                continue;
            }

            boolean reussiteNormale = lancer >= seuilMineur;
            if (!reussiteNormale) {
                engin.perdreDurabilite();
            }

            String echantillon = engin.explorer(zone);
            zone.marquerCommeLootee();
            zone.visiteZone(engin);
            mission.addPointsRecoltes(zone.getInteret());
            if (echantillon != null) {
                mission.ajouterEchantillonRecolte(echantillon);
            }

            if (reussiteNormale) {
                lancerScanBonus();
            }

            if (vehiculesOperationnels().isEmpty()) {
                return terminer(false);
            }
        }

        return terminer(true);
    }

    private boolean aDepasseLeSeuilDEchec() {
        return echecsCritiques * 100 > mission.getListeZone().size() * Parametre.getTauxChanceEchechMission();
    }

    private void lancerScanBonus() {
        List<Drones> dronesOperationnels = new ArrayList<>();
        for (Engins engin : vehiculesOperationnels()) {
            if (engin instanceof Drones) {
                dronesOperationnels.add((Drones) engin);
            }
        }
        if (dronesOperationnels.isEmpty()) {
            return;
        }

        Zone zonePotentielle = mission.getCorpsCeleste().scannerZonePotentielle(aleatoire);
        if (zonePotentielle != null) {
            Drones drone = dronesOperationnels.get(aleatoire.nextInt(dronesOperationnels.size()));
            drone.scannerZone(zonePotentielle);
            zonePotentielle.visiteZone(drone);
        }
    }

    private boolean terminer(boolean reussie) {
        mission.getCorpsCeleste().mettreAJourPourcentageVisite();
        mission.setReussie(reussie);
        mission.setTerminee(true);
        return reussie;
    }
}
