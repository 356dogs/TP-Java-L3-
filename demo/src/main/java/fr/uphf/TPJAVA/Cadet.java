package fr.uphf.TPJAVA;

import java.util.Random;
import java.util.logging.Logger;

public class Cadet extends Personne {
    private static final Logger LOGGER = Logger.getLogger(Cadet.class.getName());
    
    int level;

    public Cadet(int id, String nom, String prenom, String telephone, int level) {
        super(id, nom, prenom, telephone);
        this.level = 0;
    }

    public Cadet(int id, Random random) {
        super(id, random);
        this.level = 0;
    }

    

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }


    public void promotionOperateur(Cadet cadet) {
        if (getLevel() == 3) {
            Operateur operateur = new Operateur(getId(), getNom(), getPrenom(), getTelephone(), getLevel());
            cadet = null;
        } else {
            LOGGER.info("Le cadet n'a pas le niveau requis pour devenir opérateur.");
        }
    }
}
