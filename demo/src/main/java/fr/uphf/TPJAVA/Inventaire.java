package fr.uphf.TPJAVA;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.logging.Logger;




public class Inventaire {

    private static final Logger LOGGER = Logger.getLogger(Inventaire.class.getName());

    public static ArrayList<Cadet> cadets = new ArrayList<>();
    public static ArrayList<Operateur> operateurs = new ArrayList<>();
    public static ArrayList<DirecteurMission> directeurs = new ArrayList<>();
    public int pointsDeScience;


    public static ArrayList<Engins> engins = new ArrayList<>();
    public static ArrayList<Rovers> rovers = new ArrayList<>();
    public static ArrayList<Drones> drones = new ArrayList<>();

    
    public static LocalDate date;



    public void ajouterCadet(Cadet c) {
        cadets.add(c);
    }

    public void ajouterOperateur(Operateur o) {
        operateurs.add(o);
    }

    public void ajouterDirecteur(DirecteurMission d) {
        directeurs.add(d);
    }

    public void ajouterEngins(Engins e) {
        engins.add(e);
    }

    public void ajouterRovers(Rovers r) {
        rovers.add(r);
    }

    public void ajouterDrones(Drones d) {
        drones.add(d);
    }

    
    public void afficherInventaire() {
        LOGGER.info("Inventaire :");
        LOGGER.info("Cadets : " + cadets); 
        LOGGER.info("Opérateurs : " + operateurs);
        LOGGER.info("Directeurs : " + directeurs);
        LOGGER.info("Engins : " + engins);
        LOGGER.info("Rovers : " + rovers);
        LOGGER.info("Drones : " + drones);
    }



    public Engins operateurSpecialise (Operateur operateur) {
        
        int i = operateurs.indexOf(operateur);

        if (i == -1) {
            return null;
        }
        else if (i <= engins.size()) {
            return engins.get(i);
        }

        LOGGER.info("Il n'y a pas assez d'engins pour l'opérateurs.");
        return null;
    }
}
