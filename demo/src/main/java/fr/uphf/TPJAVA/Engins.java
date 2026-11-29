package fr.uphf.TPJAVA;

import java.util.Optional;

public abstract class Engins {
    private int id;
    private String nom;
    private String etat;
    private int durabilite = 6;

    public Engins(int id, String nom, String etat) {
        this.id = id;
        this.nom = nom;
        this.etat = "operationel";
    }

    public abstract Optional<Echantillon> explorerZone(Zone zone);

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getID()
    {return this.id;}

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
}
