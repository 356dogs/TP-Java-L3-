package fr.uphf.TPJAVA;

import java.util.logging.Logger;

public class Rovers extends Engins {
    private static final Logger LOGGER = Logger.getLogger(Rovers.class.getName());

    public String echantillon;
    
    public Rovers(int id, String nom, int x, int y, String etat, String echantillon) {
        super(id, nom, x, y, etat);
        this.echantillon = echantillon;
    }


    public void prelevement(int x, int y, Zone zone) {
        if (zone.getX() == x && zone.getY() == y) {
            if (!zone.explore.contains(this)) {
                String z = zone.echantillon(zone.getTerrain());
                if (!z.equals("-1")) {
                    this.echantillon = z;
                    LOGGER.info("Prélèvement effectué : " + this.echantillon);
                } 
                else {
                    LOGGER.warning(z);
                }
            }   
            else{
                LOGGER.info("Le rover a déjà exploré cette zone.");
            }
        }
        else{
            LOGGER.warning("Le rover a été perdu.");
        }
        
    }

}
