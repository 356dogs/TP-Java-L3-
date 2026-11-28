package fr.uphf.TPJAVA;

public final class Rovers extends Engins {
    private String echantillon;
    
    public Rovers(int id, String nom, String etat, String echantillon) {
        super(id, nom, etat);
        this.echantillon = echantillon;
    }

    public String prelevement(Zone zone) {
        String resultat = zone.echantillon(zone.getTerrain());
        if ("-1".equals(resultat)) {
            return null;
        }
        this.echantillon = resultat;
        return resultat;
    }

    public String getEchantillon() {
        return echantillon;
    }

    @Override
    public String explorer(Zone zone) {
        return prelevement(zone);
    }

}
