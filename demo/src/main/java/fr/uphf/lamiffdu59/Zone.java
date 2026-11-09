package fr.uphf.lamiffdu59;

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

    
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public String getTerrain() {
        return terrain;
    }

    public void setTerrain(String terrain) {
        this.terrain = terrain;
    }

    public int getInteret() {
        return interet;
    }

    public void setInteret(int interet) {
        this.interet = interet;
    }



}
