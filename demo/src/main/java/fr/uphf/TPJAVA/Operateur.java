package fr.uphf.TPJAVA;


import java.util.logging.Logger;

public class Operateur extends Personne {
    private static final Logger LOGGER = Logger.getLogger(Operateur.class.getName());


    int level;
    int prix;

    public Operateur(int id, String nom, String prenom, String telephone, int level, int prix) {
        super(id, nom, prenom, telephone);
        this.level = 5;
        this.prix = 15;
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

    public void promotionDirecteur(Operateur operateur) {
        if (getLevel() == 15) {
            DirecteurMission directeur = new DirecteurMission(getId(), getNom(), getPrenom(), getTelephone(), getLevel(), getPrix(), 0);
            operateur = null;
        } else {
            LOGGER.info("L'opérateur n'a pas le niveau requis pour devenir directeur de mission.");
        }
    }
    
}
