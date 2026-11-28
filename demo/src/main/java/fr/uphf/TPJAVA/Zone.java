package fr.uphf.TPJAVA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public class Zone {
    private static final Logger LOGGER = Logger.getLogger(Zone.class.getName());

    private final String terrain;
    private final int interet;
    private boolean cartographie;
    private boolean lootee;
    private final List<Engins> explore = new ArrayList<>();

    public Zone(String terrain, int interet) {
        this.terrain = Objects.requireNonNull(terrain, "Le terrain ne peut pas être null.");
        this.interet = interet;
    }

    public Zone(int interet) {
        this("inconnu", interet);
    }

    public boolean EstDejaVisiterPar(String typeVehicule) {
        if ("Rover".equalsIgnoreCase(typeVehicule)) {
            return estDejaVisiteePar(Rovers.class);
        }
        if ("Drone".equalsIgnoreCase(typeVehicule)) {
            return estDejaVisiteePar(Drones.class);
        }
        return false;
    }

    public boolean estDejaVisiteePar(Class<? extends Engins> typeVehicule) {
        Objects.requireNonNull(typeVehicule, "Le type de véhicule ne peut pas être null.");
        return explore.stream().anyMatch(typeVehicule::isInstance);
    }

    public void visiteZone(Engins engin) {
        explore.add(Objects.requireNonNull(engin, "Le véhicule ne peut pas être null."));
    }

    public String echantillon(String terrain) {
        if ("plaine".equalsIgnoreCase(terrain)) {
            return "roche";
        }
        if ("cratère".equalsIgnoreCase(terrain)) {
            return "masse";
        }
        if ("falaise".equalsIgnoreCase(terrain)) {
            return "poussière";
        }
        if ("glace".equalsIgnoreCase(terrain)) {
            return "glace";
        }
        LOGGER.warning("Terrain inconnu : " + terrain);
        return "-1";
    }

    public boolean aEteCartographie() {
        return cartographie;
    }

    public void cartographier() {
        cartographie = true;
    }

    public boolean estLootee() {
        return lootee;
    }

    public void marquerCommeLootee() {
        lootee = true;
    }

    public String getTerrain() {
        return terrain;
    }

    public int getInteret() {
        return interet;
    }

    public List<Engins> getEnginsQuiOntExplore() {
        return Collections.unmodifiableList(explore);
    }
}
