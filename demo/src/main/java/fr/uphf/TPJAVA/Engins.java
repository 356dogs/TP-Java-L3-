package fr.uphf.TPJAVA;

public abstract class Engins {
    private int id;
    private String nom;
    private int x;
    private int y;
    private String etat;
    private int durabilite = 6;

    public Engins(int id, String nom, String etat) {
        this.id = id;
        this.nom = nom;
        this.etat = etat == null || etat.trim().isEmpty() ? "operationel" : etat;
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

    public int getDurabiliteResante() {
        return durabilite;
    }

    public int getDurabiliteRestante() {
        return durabilite;
    }

    public void perdreDurabilite() {
        if (durabilite > 0) {
            durabilite--;
            if (durabilite == 0) {
                this.etat = "en panne";
            }
        } else {
            this.etat = "en panne";
        }
    }

    public boolean estOperationel() {
        return durabilite > 0 && "operationel".equalsIgnoreCase(etat);
    }

    public abstract String explorer(Zone zone);
}
