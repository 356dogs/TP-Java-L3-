package fr.uphf.TPJAVA;

public class GestionEvolution extends Cadet {

    public GestionEvolution(int id, String nom, String prenom, String telephone, int level, int prix) {
        super(id, nom, prenom, telephone, level, prix);
    }

    public void promotionOperateur() {
        if (getLevel() == 5) {
            Operateur operateur = new Operateur(getId(), getNom(), getPrenom(), getTelephone(), getLevel(), getPrix());
            
        } else {
            System.out.println("Le cadet n'a pas le niveau requis pour devenir opérateur.");
        }
    }

    public void promotionDirecteur() {
        if (getLevel() == 15) {
            DirecteurMission directeur = new DirecteurMission(getId(), getNom(), getPrenom(), getTelephone(), getLevel(), getPrix(), 0);
        } else {
            System.out.println("L'opérateur n'a pas le niveau requis pour devenir directeur de mission.");
        }
    }

    public void retraite() {
        if (getLevel() == 20) {
        } 
    }
}
