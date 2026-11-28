package fr.uphf.TPJAVA;

import java.util.logging.Logger;

public class Cadet extends Personne {
    private static final Logger LOGGER = Logger.getLogger(Cadet.class.getName());
    
    int level;
    int prix;

    public Cadet(int id, String nom, String prenom, String telephone, int level, int prix) {
        super(id, nom, prenom, telephone);
        this.level = 0;
        this.prix = 10;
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

    public void promotionOperateur(Cadet cadet) {
        if (getLevel() == 5) {
            Operateur operateur = new Operateur(getId(), getNom(), getPrenom(), getTelephone(), getLevel(), getPrix());
            cadet = null;
        } else {
            LOGGER.info("Le cadet n'a pas le niveau requis pour devenir opérateur.");
        }
    }
}
