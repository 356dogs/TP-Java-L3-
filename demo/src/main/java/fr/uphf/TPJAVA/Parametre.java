package fr.uphf.TPJAVA;

public final class Parametre {

    private static long graine;
    private static int CHANCE_ECHECH_MINEUR = 20;
    private static int CHANCE_ECHEC_CRITIQUE = 10;
    private static int TAUX_ECHEC_MISSION_POURCENT = 70;
    private static final int LIMITE_MISSIONS_EN_COURS = 3;
    private static final int TEMPS_PAR_ZONE_MILLIS = 200;

    public static long getGraine(){return Parametre.graine;}

    public static int getChanceEchecMineur(){return Parametre.CHANCE_ECHECH_MINEUR;}
    public static int getChanceEchecCritique(){return Parametre.CHANCE_ECHEC_CRITIQUE;}
    public static int getTauxChanceEchechMission(){return Parametre.TAUX_ECHEC_MISSION_POURCENT;}
    public static int getLimiteMissionsEnCours(){return LIMITE_MISSIONS_EN_COURS;}
    public static int getTempsParZoneMillis(){return TEMPS_PAR_ZONE_MILLIS;}
    

}
