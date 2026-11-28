package fr.uphf.TPJAVA;

public final class Drones extends Engins {
    public Drones(int id, String nom, String etat) {
        super(id, nom, etat);
    }

    public void scannerZone(Zone zone) {
        zone.cartographier();
    }

    @Override
    public String explorer(Zone zone) {
        scannerZone(zone);
        return null;
    }
}
