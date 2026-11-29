package fr.uphf.TPJAVA;

import java.util.Objects;

public final class Echantillon {
    private final String type;
    private final int interet;

    public Echantillon(String type, int interet) {
        this.type = Objects.requireNonNull(type, "Le type d'échantillon ne peut pas être null.");
        this.interet = interet;
    }

    public String getType() {
        return type;
    }

    public int getInteret() {
        return interet;
    }

    @Override
    public String toString() {
        return type + " (intérêt : " + interet + ")";
    }
}
