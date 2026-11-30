package fr.uphf.TPJAVA.GestionMission;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "mission_report")
public class RapportMission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomMission;

    @Column(nullable = false)
    private LocalDateTime dateRapport;

    @Column(nullable = false)
    private String corpsCeleste;

    @Column(nullable = false)
    private int nombreZonesExplorees;

    @Column(nullable = false)
    private int nombreEchantillons;

    @Column(nullable = false)
    private int interetScientifiqueTotal;

    @Column(nullable = false)
    private boolean reussie;

    @Column(nullable = false)
    private int budget;

    protected RapportMission() {
    }

    public RapportMission(Mission mission) {
        this.nomMission = mission.getNom();
        this.dateRapport = LocalDateTime.now();
        this.corpsCeleste = mission.getCorpsCeleste().getNom();
        this.nombreZonesExplorees = mission.getNombreZonesExplorees();
        this.nombreEchantillons = mission.getEchantillonsRecoltes().size();
        this.interetScientifiqueTotal = mission.getInteretScientifiqueTotal();
        this.reussie = mission.isReussie();
        this.budget = mission.getBudget();
    }

    public Long getId() {
        return id;
    }

    public String getNomMission() {
        return nomMission;
    }

    public LocalDateTime getDateRapport() {
        return dateRapport;
    }

    public String getCorpsCeleste() {
        return corpsCeleste;
    }

    public int getNombreZonesExplorees() {
        return nombreZonesExplorees;
    }

    public int getNombreEchantillons() {
        return nombreEchantillons;
    }

    public int getInteretScientifiqueTotal() {
        return interetScientifiqueTotal;
    }

    public boolean isReussie() {
        return reussie;
    }

    public int getBudget() {
        return budget;
    }

    @Override
    public String toString() {
        return nomMission + " | " + corpsCeleste + " | "
                + nombreZonesExplorees + " zones explorées | "
                + nombreEchantillons + " échantillons | intérêt "
                + interetScientifiqueTotal + " | "
                + (reussie ? "réussie" : "échouée") + " | budget " + budget;
    }
}
