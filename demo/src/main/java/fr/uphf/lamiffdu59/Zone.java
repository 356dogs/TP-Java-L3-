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



}
