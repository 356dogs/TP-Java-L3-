package fr.uphf.TPJAVA;

import java.util.ArrayList;

public class Zone {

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
            System.out.println("Exploration de la zone : " + this.getTerrain());
            this.explore.add(engin);
        } 
        else {
            System.out.println(engin.getNom() + " n'est pas dans la bonne zone.");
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
            return "terrain inconnu : aucun échantillons trouvés.";
        }
    }


    public boolean estCartographier(Engins engin) {
        if (this.getX() == engin.getX() && this.getY() == engin.getY()) {
            if(!this.explore.contains(engin)){
                this.cartographie = true;
                System.out.println("Cartographie de la zone : " + this.getTerrain());
                return true;
            }
            else{
                System.out.println(engin.getNom() + " a déjà exploré cette zone.");
                return false;
            }
        } 
        else {
            System.out.println(engin.getNom() + " n'est pas dans la bonne zone.");
            return false;
        }
    }
}
