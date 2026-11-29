package fr.uphf.TPJAVA;

import java.util.logging.Logger;

public class DirecteurMission extends Personne {
    private static final Logger LOGGER = Logger.getLogger(DirecteurMission.class.getName());
    
    int level;
    int prix;
    int budget = 0;

    public DirecteurMission(int id, String nom, String prenom, String telephone, int level, int prix, int budget) {
        super(id, nom, prenom, telephone);
        this.level = 10;
        this.prix = 20;
        this.budget = budget;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getPrix() {
        return prix;
    }

    public void setPrix(int prix) {
        this.prix = prix;
    }

    public int getBudget() {
        return budget;
    }

    public void setBudget(int budget) {
        this.budget = budget;
    }

    public void retraite(DirecteurMission directeur) {
        if (getLevel() == 20) {
            directeur = null;
        } else {
            LOGGER.info("Le directeur de mission n'a pas le niveau requis pour prendre sa retraite.");
        }
    }
    
}
