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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
