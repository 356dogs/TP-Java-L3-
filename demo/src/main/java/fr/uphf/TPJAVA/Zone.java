package fr.uphf.TPJAVA;

import java.util.ArrayList;
import java.util.logging.Logger;

public class Zone {
    private static final Logger LOGGER = Logger.getLogger(Zone.class.getName());

    private int x;
    private int y;
    private String terrain;
    private int interet;
    private boolean cartographie;
    ArrayList<Engins> explore = new ArrayList<Engins>();


    public Zone(int x, int y, String terrain, int interet) {
        this.x = x;
        this.y = y;
        this.terrain = terrain;
        this.interet = interet;
        this.cartographie = false;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public String getTerrain() {
        return terrain;
    }

    public int getInteret() {
        return interet;
    }

    public boolean EstDejaVisiterPar(String typeVehicule) {
    for (Engins engin : explore) {
        if ("Rover".equalsIgnoreCase(typeVehicule) && engin instanceof Rovers) {
            return true;
        }
        if ("Drone".equalsIgnoreCase(typeVehicule) && engin instanceof Drones) {
            return true;
        }
    }
    return false;
}


    public void estExplorer(Engins engin) {
        if (this.getX() == engin.getX() && this.getY() == engin.getY()) {
            LOGGER.info("Exploration de la zone : " + this.getTerrain());
            this.explore.add(engin);
        } 
        else {
            LOGGER.warning(engin.getNom() + " n'est pas dans la bonne zone.");
        }
    }


    public String echantillon(String terrain){
        if ("plaine".equalsIgnoreCase(terrain)) {
            return "roche";
        }
        else if ("cratère".equalsIgnoreCase(terrain)) {
            return "masse";
        }
        else if ("falaise".equalsIgnoreCase(terrain)) {
            return "poussière";
        }
        else if ("glace".equalsIgnoreCase(terrain)) {
            return "glace";
        }
        else {
            LOGGER.warning("-1");
            return "-1";
        }
    }


    public boolean estCartographier(Engins engin) {
        if (this.getX() == engin.getX() && this.getY() == engin.getY()) {
            if(!this.explore.contains(engin)){
                this.cartographie = true;
                LOGGER.info("Cartographie de la zone : " + this.getTerrain());
                return true;
            }
            else{
                LOGGER.info(engin.getNom() + " a déjà exploré cette zone.");
                return false;
            }
        } 
        else {
            LOGGER.warning(engin.getNom() + " n'est pas dans la bonne zone.");
            return false;
        }
    }
}
