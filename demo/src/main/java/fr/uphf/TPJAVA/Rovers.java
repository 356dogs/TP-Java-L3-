package fr.uphf.TPJAVA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Rovers extends Engins {
    private final List<Echantillon> echantillons = new ArrayList<>();
    
    public Rovers(int id, String nom, String etat) {
        super(id, nom, etat);
    }

    public Optional<Echantillon> prelevement(Zone zone) {
        Objects.requireNonNull(zone, "La zone ne peut pas être null.");
        if (!estOperationel() || zone.aEteLootee()) {
            return Optional.empty();
        }

        Echantillon echantillon = zone.getEchantillonPotentiel();
        echantillons.add(echantillon);
        zone.marquerCommeLootee();
        zone.visiteZone(this);
        return Optional.of(echantillon);
    }

    public List<Echantillon> getEchantillons() {
        return Collections.unmodifiableList(echantillons);
    }

    @Override
    public Optional<Echantillon> explorerZone(Zone zone) {
        return prelevement(zone);
    }
}
