package fr.uphf.TPJAVA;

public final class Parametre {

    private static long graine;
    private static int CHANCE_ECHECH_MINEUR = 20;
    private static int CHANCE_ECHEC_CRITIQUE = 10;
    private static int TAUX_ECHEC_MISSION_POURCENT = 70;

    public static long getGraine(){return Parametre.graine;}

    public static int getChanceEchecMineur(){return Parametre.CHANCE_ECHECH_MINEUR;}
    public static int getChanceEchecCritique(){return Parametre.CHANCE_ECHEC_CRITIQUE;}
    public static int getTauxChanceEchechMission(){return Parametre.TAUX_ECHEC_MISSION_POURCENT;}
    

}
