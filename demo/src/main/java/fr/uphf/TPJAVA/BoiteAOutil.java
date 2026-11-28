package fr.uphf.TPJAVA;

import java.util.ArrayList;
import java.util.Random;

public class BoiteAOutil {
    public static ArrayList<Engins> getRandomEngin(ArrayList<Engins> liste)
    {
        Random aleatoire = new Random(Parametre.getGraine());
        aleatoire.int(liste.size());
        return liste[aleatoire.nextInt()
    }

}
