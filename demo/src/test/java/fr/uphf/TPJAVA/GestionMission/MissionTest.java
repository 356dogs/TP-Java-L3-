package fr.uphf.TPJAVA.GestionMission;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import fr.uphf.TPJAVA.Cadet;
import fr.uphf.TPJAVA.CorpsCeleste;
import fr.uphf.TPJAVA.DirecteurMission;
import fr.uphf.TPJAVA.Drones;
import fr.uphf.TPJAVA.Operateur;
import fr.uphf.TPJAVA.Rovers;
import fr.uphf.TPJAVA.Zone;

class MissionTest {
    private CorpsCeleste corpsCeleste;
    private DirecteurMission directeur;
    private Mission mission;

    @BeforeEach
    void setUp() {
        corpsCeleste = new CorpsCeleste("Mars", true);
        directeur = new DirecteurMission(1, "Durand", "Alice", "000", 10, 100);
        mission = new Mission("Exploration", corpsCeleste, LocalDate.of(2026, 1, 1), 50, directeur);
        mission.ajouterCadet(new Cadet(2, "Martin", "Leo", "001", 0));
        mission.ajouterOperateur(new Operateur(3, "Bernard", "Ines", "002", 5));
        mission.ajouterVehicule(new Rovers(4, "Rover-1", "operationel"));
        mission.ajouterZone(new Zone("plaine", 10));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -100})
    void refuseUnBudgetNegatif(int budget) {
        assertThrows(IllegalArgumentException.class,
                () -> new Mission("Exploration", corpsCeleste, LocalDate.now(), budget, directeur));
    }

    @Test
    void suitLesTransitionsValides() {
        assertTrue(mission.verifierValiditeMission());
        assertTrue(mission.setStatutPLANIFIEE());
        assertTrue(mission.setStatutEN_COURS());
        assertTrue(mission.setStatutREUSSIE());
        assertTrue(mission.isTerminee());
        assertTrue(mission.isReussie());
        assertFalse(mission.setStatutECHEC());
    }

    @Test
    void refuseLesTransitionsDansLeMauvaisOrdre() {
        assertFalse(mission.setStatutEN_COURS());
        assertFalse(mission.setStatutREUSSIE());
        assertFalse(mission.setStatutECHEC());
        assertFalse(mission.isTerminee());
    }

    @Test
    void refuseUnDroneSurUnCorpsSansAtmosphere() {
        CorpsCeleste sansAtmosphere = new CorpsCeleste("Lune", false);
        Mission missionAvecDrone = new Mission(
                "Survol", sansAtmosphere, LocalDate.now(), 20, directeur);
        missionAvecDrone.ajouterCadet(new Cadet(5, "Petit", "Noa", "003", 0));
        missionAvecDrone.ajouterOperateur(new Operateur(6, "Roux", "Eli", "004", 5));
        missionAvecDrone.ajouterVehicule(new Drones(7, "Drone-1", "operationel"));
        missionAvecDrone.ajouterZone(new Zone("cratère", 5));

        assertFalse(missionAvecDrone.setStatutPLANIFIEE());
    }

    @Test
    void refuseAffectationDUnVehiculeEnPanne() {
        Rovers roverEnPanne = new Rovers(8, "Rover-panne", "operationel");
        for (int i = 0; i < 6; i++) {
            roverEnPanne.perdreDurabilite();
        }

        assertThrows(IllegalArgumentException.class, () -> mission.ajouterVehicule(roverEnPanne));
    }
}
