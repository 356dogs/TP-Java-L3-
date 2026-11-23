package fr.uphf.TPJAVA;

public class Rovers extends Engins {

    public String echantillon;
    
    public Rovers(int id, String nom, int x, int y, String etat, String echantillon) {
        super(id, nom, x, y, etat);
        this.echantillon = echantillon;
    }


    public void prelevement(int x, int y, Zone zone) {
        if (zone.getX() == x && zone.getY() == y) {
            if (!zone.explore.contains(this)) {
                String z = zone.echantillon(zone.getTerrain());
                if (!z.equals("terrain inconnu : aucun échantillons trouvés.")) {
                    this.echantillon = z;
                    System.out.println("Prélèvement effectué : " + this.echantillon);
                } 
                else {
                    System.out.println(z);
                }
            }   
            else{
                System.out.println("Le rover a déjà exploré cette zone.");
            }
        }
        else{
            System.out.println("Le rover a été perdu.");
        }
        
    }

}
