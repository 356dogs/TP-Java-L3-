package fr.uphf.TPJAVA;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Random;

import org.junit.jupiter.api.Test;

class PersonneTest {
    @Test
    void genereLaMemeIdentiteAvecLaMemeGraine() {
        Cadet premier = new Cadet(1, new Random(42));
        Cadet second = new Cadet(2, new Random(42));

        assertEquals(premier.getNom(), second.getNom());
        assertEquals(premier.getPrenom(), second.getPrenom());
        assertEquals(premier.getTelephone(), second.getTelephone());
        assertNotNull(premier.getTelephone());
    }
}
