package fr.uphf.TPJAVA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;


public final class BoiteAOutil {
    public static final Random aleatoire = new Random(Parametre.getGraine());

    private BoiteAOutil() {
    }

    public static Engins getRandomEnginDispo(ArrayList<Engins> liste) {
        if (liste.isEmpty()) {
            throw new IllegalArgumentException("La liste de véhicules ne peut pas être vide.");
        }

        ArrayList<Engins> copie = new ArrayList<>(liste);
        Collections.shuffle(copie);

        // on itère a travers la liste ordonnée de manière aleatoire et on choisit le premier vehicule capable.
        for(int i=0; i<copie.size();i++)
        {
            if(copie.get(i).estOperationel())
            {
                return copie.get(i);
            }
        }

        return null;
    }
}
