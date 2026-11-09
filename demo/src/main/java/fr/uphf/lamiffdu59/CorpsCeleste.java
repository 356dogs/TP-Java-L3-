package fr.uphf.lamiffdu59;

import java.util.ArrayList;

public class CorpsCeleste extends Zone {

    private String nom;
    private boolean atmosphere;
    ArrayList<Zone> carte = new ArrayList<Zone>();

    
    public CorpsCeleste(String nom, boolean atmosphere) {
        super(0, 0, nom, 0);
        this.nom = nom;
        this.atmosphere = atmosphere;
    }

    // Getters and setters
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public boolean isAtmosphere() {
        return atmosphere;
    }

    public void setAtmosphere(boolean atmosphere) {
        this.atmosphere = atmosphere;
    }

    
}
