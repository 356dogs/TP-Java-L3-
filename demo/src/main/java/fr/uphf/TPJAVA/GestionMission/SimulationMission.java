package fr.uphf.TPJAVA.GestionMission;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Optional;

import fr.uphf.TPJAVA.BoiteAOutil;
import fr.uphf.TPJAVA.Echantillon;
import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Parametre;
import fr.uphf.TPJAVA.Zone;

public class SimulationMission {
    private final Mission mission;
    private final Random aleatoire;
    private int echecsCritiques;

    public SimulationMission(Mission mission) {
        this.mission = mission;
        this.aleatoire = new Random(Parametre.getGraine());
        this.echecsCritiques = 0;
    }

    public boolean lancerSimulation() {
        if (mission.isTerminee()) {
            throw new IllegalStateException("Cette mission a déjà été terminée.");
        }
        if (mission.getListeZone().isEmpty()) {
            throw new IllegalStateException("La mission doit contenir au moins une zone.");
        }

        for (Zone zone : mission.getListeZone()) {
            Engins vehiculeChoisi = BoiteAOutil.getRandomEnginDispo(mission.getListeVehiculesMission());
            if (vehiculeChoisi == null) {
                //aucun vehicules dispo fin de la mission de manière prémature
                return terminer();
            }

            int lancer = aleatoire.nextInt(100);

            if (lancer <= Parametre.getChanceEchecCritique()) {
                this.echecsCritiques++;
                vehiculeChoisi.perdreDurabilite();
                continue;
            } 
            else if (lancer <= Parametre.getChanceEchecMineur()) {
                vehiculeChoisi.perdreDurabilite();
            }

            Optional<Echantillon> ech = vehiculeChoisi.explorerZone(zone);
            if(!ech.isEmpty())
            {    
                mission.ajouterEchantillonRecolte(ech.get());
            }
        }

        return terminer();
    }

    private boolean aDepasseLeSeuilDEchec() {
        return echecsCritiques * 100 > mission.getListeZone().size() * Parametre.getTauxChanceEchechMission();
    }

    private synchronized boolean terminer() 
    {
        mission.getCorpsCeleste().mettreAJourPourcentageVisite();
        if(aDepasseLeSeuilDEchec())
        {
            mission.setStatutECHEC();
        }
        else
        {
            mission.setStatutREUSSIE();
        }
        return mission.isReussie();
    }
}
