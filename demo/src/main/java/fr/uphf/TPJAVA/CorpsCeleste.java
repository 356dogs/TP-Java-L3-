package fr.uphf.TPJAVA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class CorpsCeleste {
    private final String nom;
    private final boolean atmosphere;
    private double pourcentageExplore;
    public final List<Zone> carte = new ArrayList<>();

    public CorpsCeleste(String nom, boolean atmosphere) {
        this.nom = Objects.requireNonNull(nom, "Le nom ne peut pas être null.");
        this.atmosphere = atmosphere;
    }

    public void ajouterZone(Zone zone) {
        Zone zoneValidee = Objects.requireNonNull(zone, "La zone ne peut pas être null.");
        if (!carte.contains(zoneValidee)) {
            carte.add(zoneValidee);
        }
    }

    public List<Zone> getCarte() {
        return Collections.unmodifiableList(carte);
    }

    public List<Zone> zonesDisponible() {
        List<Zone> disponibles = new ArrayList<>();
        for (Zone zone : carte) {
            if (zone.aEteCartographie()) {
                disponibles.add(zone);
            }
        }
        return Collections.unmodifiableList(disponibles);
    }

    public void cartographierAleatoirementZones(int nombreDeZones) {
        if (nombreDeZones < 0) {
            throw new IllegalArgumentException("Le nombre de zones ne peut pas être négatif.");
        }

        List<Zone> nonCartographiees = new ArrayList<>();
        for (Zone zone : carte) {
            if (!zone.aEteCartographie()) {
                nonCartographiees.add(zone);
            }
        }

        Collections.shuffle(nonCartographiees, new Random(Parametre.getGraine()));
        int aCartographier = Math.min(nombreDeZones, nonCartographiees.size());
        for (int i = 0; i < aCartographier; i++) {
            nonCartographiees.get(i).cartographier();
        }
        mettreAJourPourcentageVisite();
    }

    public Zone scannerZonePotentielle(Random aleatoire) {
        Objects.requireNonNull(aleatoire, "Le générateur aléatoire ne peut pas être null.");
        List<Zone> potentielles = new ArrayList<>();
        for (Zone zone : carte) {
            if (!zone.aEteCartographie()) {
                potentielles.add(zone);
            }
        }
        if (potentielles.isEmpty()) {
            return null;
        }
        return potentielles.get(aleatoire.nextInt(potentielles.size()));
    }

    public double mettreAJourPourcentageVisite() {
        if (carte.isEmpty()) {
            pourcentageExplore = 0;
            return pourcentageExplore;
        }

        int zonesCartographiees = 0;
        for (Zone zone : carte) {
            if (zone.aEteCartographie()) {
                zonesCartographiees++;
            }
        }
        pourcentageExplore = zonesCartographiees * 100.0 / carte.size();
        this.pourcentageExplore = pourcentageExplore;
        return pourcentageExplore;
    }

    public double getPourcentageExplore() {
        return pourcentageExplore;
    }

    public String getNom() {
        return nom;
    }

    public boolean aUneAtmosphere() {
        return atmosphere;
    }
}
