package fr.uphf.TPJAVA;

import java.util.logging.Logger;

public class GestionEvolution extends Cadet {
    private static final Logger LOGGER = Logger.getLogger(GestionEvolution.class.getName());

    public GestionEvolution(int id, String nom, String prenom, String telephone, int level) {
        super(id, nom, prenom, telephone, level);
    }

    public void promotionOperateur() {
        if (getLevel() == 5) {
            Operateur operateur = new Operateur(getId(), getNom(), getPrenom(), getTelephone(), getLevel());
            
        } else {
            LOGGER.warning("Le cadet n'a pas le niveau requis pour devenir opérateur.");
        }
    }

    public void promotionDirecteur() {
        if (getLevel() == 15) {
            DirecteurMission directeur = new DirecteurMission(getId(), getNom(), getPrenom(), getTelephone(), getLevel(), 0);
        } else {
            LOGGER.warning("L'opérateur n'a pas le niveau requis pour devenir directeur de mission.");
        }
    }

    public void retraite() {
        if (getLevel() == 20) {
        } 
    }
}
