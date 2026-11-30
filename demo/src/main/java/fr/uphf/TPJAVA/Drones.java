package fr.uphf.TPJAVA;

import java.util.Objects;
import java.util.Optional;

public final class Drones extends Engins {
    public Drones(int id, String nom, String etat) {
        super(id, nom, etat);
    }

    public void scannerZone(Zone zone) {
        Objects.requireNonNull(zone, "La zone ne peut pas être null.");
        zone.getCorpsCeleste().cartographierAleatoirementZones(1);
    }

    @Override
    public Optional<Echantillon> explorerZone(Zone zone) {
        scannerZone(zone);
        return Optional.empty();
    }
}
