package fr.uphf.TPJAVA;

import java.util.ArrayList;

public class Zone {

    private int x;
    private int y;
    private String terrain;
    private int interet;
    ArrayList<Engins> explore = new ArrayList<Engins>();


    public Zone(int x, int y, String terrain, int interet) {
        this.x = x;
        this.y = y;
        this.terrain = terrain;
        this.interet = interet;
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



}
