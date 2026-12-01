package fr.uphf.TPJAVA;


import java.util.Random;
import java.util.logging.Logger;

public class Operateur extends Personne {
    private static final Logger LOGGER = Logger.getLogger(Operateur.class.getName());


    int level;

    public Operateur(int id, String nom, String prenom, String telephone, int level) {
        super(id, nom, prenom, telephone);
        this.level = 5;
    }

    public Operateur(int id, Random random) {
        super(id, random);
        this.level = 5;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    

    public void promotionDirecteur(Operateur operateur) {
        if (getLevel() == 15) {
            DirecteurMission directeur = new DirecteurMission(getId(), getNom(), getPrenom(), getTelephone(), getLevel(), 0);
            operateur = null;
        } else {
            LOGGER.info("L'opérateur n'a pas le niveau requis pour devenir directeur de mission.");
        }
    }
    
}
