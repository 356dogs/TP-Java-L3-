package fr.uphf.TPJAVA;

public class Parametre {

    private static long graine;
    private static final int CHANCE_ECHECH_MINEUR = 20; //20%
    private static final int CHANCE_ECHEC_CRITIQUE = 10; //10%

    public static long getGraine(){return Parametre.graine;}

    public static int getChanceEchecMineur(){return Parametre.CHANCE_ECHECH_MINEUR;}
    public static int getChanceEchecCritique(){return Parametre.CHANCE_ECHEC_CRITIQUE;}
    

}
