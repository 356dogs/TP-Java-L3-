package fr.uphf.TPJAVA;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RoversTest {
    private Rovers rover;
    private Zone zone;

    @BeforeEach
    void setUp() {
        rover = new Rovers(1, "Rover-1", "operationel");
        zone = new Zone("plaine", 10);
    }

    @Test
    void recolteUnEchantillonUneSeuleFois() {
        var premierPrelevement = rover.explorerZone(zone);

        assertTrue(premierPrelevement.isPresent());
        assertEquals("roche", premierPrelevement.orElseThrow().getType());
        assertTrue(zone.aEteLootee());
        assertEquals(1, rover.getEchantillons().size());
        assertTrue(zone.getEnginsQuiOntExplore().contains(rover));

        assertTrue(rover.explorerZone(zone).isEmpty());
        assertEquals(1, rover.getEchantillons().size());
    }

    @Test
    void neRecoltePasSiLeRoverEstEnPanne() {
        for (int i = 0; i < 6; i++) {
            rover.perdreDurabilite();
        }

        assertFalse(rover.estOperationel());
        assertTrue(rover.explorerZone(zone).isEmpty());
        assertFalse(zone.aEteLootee());
    }
}
