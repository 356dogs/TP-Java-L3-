package fr.uphf.TPJAVA;

public abstract class Engins {

    private int id;
    private String nom;
    private int x;
    private int y;
    private String etat;

    public Engins(int id, String nom, int x, int y, String etat) {
        this.id = id;
        this.nom = nom;
        this.x = x;
        this.y = y;
        this.etat = etat;
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public String getEtat() {
        return etat;
    }
    
}
