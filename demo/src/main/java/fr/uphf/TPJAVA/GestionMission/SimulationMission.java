package fr.uphf.TPJAVA.GestionMission;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import fr.uphf.TPJAVA.Engins;
import fr.uphf.TPJAVA.Parametre;
import fr.uphf.TPJAVA.Zone;

public class SimulationMission {
    private static int compteurMission = 0;
    private static int compteurMissionLancee = 0;
    
    private int id;
    private Mission mission;

    public SimulationMission(Mission mission) {
        this.id = compteurMission;
        SimulationMission.compteurMission++;
        this.mission = java.util.Objects.requireNonNull(mission, "La mission ne peut pas être null.");
    }

    public boolean lancerSimulation() {
        List<Engins> vehicules = mission.getListeVehiculesMission();

        if (this.mission.getListeZone().isEmpty()) {
            throw new IllegalStateException("La mission doit contenir au moins une zone.");
        }

        pointsRecoltes = 0;
        terminee = false;
        reussie = false;
        Random aleatoire = new Random(Parametre.getGraine());
        compteurMissionLancee++;

        for (Zone zone : mission.getListeZone()) {
            //TODO check la vie des vehicules et rater la mission si les vehicules 

            mission.pointsRecoltes += zone.getInteret();
            String echantillon = zone.echantillon(zone.getTerrain());
            if (!echantillon.startsWith("terrain inconnu")) {
                echantillonsRecoltes.add(echantillon);
            }

            boolean peutPasser = false;

            while (!peutPasser) {
                int lancer = aleatoire.nextInt(101);
                
                //check si on ne peut pas passer (echec critique)
                if(lancer <= Parametre.getChanceEchecCritique()) // echec critique
                {
                    this.mission.getListeVehiculesMission().
                }
                else if(lancer <= Parametre.getChanceEchecCritique() + Parametre.getChanceEchecMineur()) // echec mineur
                // on aditionne echec critique et echec mineur (sait que lancer se situe entre getChanceCritique + 1 et 100 donc il faut ajouter getChanceEchecCritque pour ne pas faire de sur comptage)
                {
                    
                    peutPasser = true;
                }
                else //réussite, on a le droit de passer de zone et de lancer pour découvrir une zone
                {
                    //TODO faire le lancer et code de la découverte


                    peutPasser = true;
                }
            }
        }

        this.mission.setTerminee(true);
        this.mission.setReussie(true);
        return true;
    }

}