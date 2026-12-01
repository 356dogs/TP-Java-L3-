package fr.uphf.TPJAVA;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CorpsCelesteTest {
    private CorpsCeleste corpsCeleste;

    @BeforeEach
    void setUp() {
        corpsCeleste = new CorpsCeleste("Mars", true);
        for (int i = 0; i < 5; i++) {
            corpsCeleste.ajouterZone(new Zone("plaine", 10 + i));
        }
    }

    @Test
    void cartographieLeNombreDemandeEtMetAJourLePourcentage() {
        corpsCeleste.cartographierAleatoirementZones(2);

        long zonesCartographiees = corpsCeleste.getCarte().stream()
                .filter(Zone::aEteCartographie)
                .count();
        assertEquals(2, zonesCartographiees);
        assertEquals(40.0, corpsCeleste.getPourcentageExplore(), 0.0001);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -5})
    void refuseUnNombreDeZonesNegatif(int nombreDeZones) {
        assertThrows(IllegalArgumentException.class,
                () -> corpsCeleste.cartographierAleatoirementZones(nombreDeZones));
    }

    @Test
    void selectionneUneZoneNonCartographieeAvecUneGraineFixe() {
        Zone zone = corpsCeleste.scannerZonePotentielle(new Random(42));

        assertNotNull(zone);
        assertTrue(corpsCeleste.getCarte().contains(zone));
        assertFalse(zone.aEteCartographie());
    }
}
