package fr.uphf.TPJAVA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Zone {
    private static int compteurNBZones = 0;
    private final int id;
    private final CorpsCeleste corpsCeleste;
    private final String terrain;
    private final Echantillon echantillonPotentiel;
    private volatile boolean cartographie;
    private volatile boolean lootee;
    private final List<Engins> explore = new ArrayList<>();

    public Zone(String terrain, int interet) {
        this(null, terrain, interet);
    }

    private Zone(CorpsCeleste astre, String terrain, int interet) {
        this.terrain = Objects.requireNonNull(terrain, "Le terrain ne peut pas être null.");
        this.corpsCeleste = astre;
        this.echantillonPotentiel = new Echantillon(typeEchantillonPour(terrain), interet);
        compteurNBZones++;
        this.id = compteurNBZones;
    }

    public Zone(int interet) {
        this("inconnu", interet);
    }

    public Zone(CorpsCeleste astre, int interet) {
        this(astre, "inconnu", interet);
    }
    
    public int getId() {
        return id;
    }

    private static String typeEchantillonPour(String terrain) {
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
        return terrain;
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

    public Echantillon getEchantillonPotentiel() {
        return echantillonPotentiel;
    }

    public boolean aEteCartographie() {
        return cartographie;
    }

    public void cartographier() {
        cartographie = true;
    }

    public boolean aEteLootee() {
        return lootee;
    }

    public void marquerCommeLootee() {
        lootee = true;
    }

    public String getTerrain() {
        return terrain;
    }

    public int getInteret() {
        return echantillonPotentiel.getInteret();
    }

    public List<Engins> getEnginsQuiOntExplore() {
        return Collections.unmodifiableList(explore);
    }

    public CorpsCeleste getCorpsCeleste(){return this.corpsCeleste;}
}
