package fr.uphf.TPJAVA;

import java.util.List;
import java.util.Objects;
import java.util.Random;

public final class BoiteAOutil {
    public static final Random aleatoire = new Random(Parametre.getGraine());

    private BoiteAOutil() {
    }

    public static Engins getRandomEngin(List<? extends Engins> liste) {
        Objects.requireNonNull(liste, "La liste de véhicules ne peut pas être null.");
        if (liste.isEmpty()) {
            throw new IllegalArgumentException("La liste de véhicules ne peut pas être vide.");
        }
        return liste.get(aleatoire.nextInt(liste.size()));
    }
}
