package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import reseau.GenerateurCode;

class TestGenerateurCode {

    @Test
    void testAlphabet() {
        assertEquals(31, GenerateurCode.ALPHABET.length(), "31 caractères");
        for (char interdit : "ILO01".toCharArray()) {
            assertEquals(-1, GenerateurCode.ALPHABET.indexOf(interdit),
                "l'alphabet ne contient pas " + interdit);
        }
    }

    @Test
    void testLongueur() {
        assertEquals(6, GenerateurCode.generer().length(), "Le code a une longueur de 6 cararctères");
    }

    @Test
    void testCaracteresAutorises() {
        for (int i = 0; i < 1000; i++) {
            String code = GenerateurCode.generer();
            for (char c : code.toCharArray()) {
                assertTrue(GenerateurCode.ALPHABET.indexOf(c) >= 0,
                    "caractère hors alphabet : " + c + " dans " + code);
            }
        }
    }

    @Test
    void testCodesDifferents() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            codes.add(GenerateurCode.generer());
        }
        assertTrue(codes.size() >= 990, "presque tous les codes sont différents (" + codes.size() + "/1000)");
    }

    @Test
    void testNormaliser() {
        assertEquals("K7M2QX", GenerateurCode.normaliser(" k7m2qx "));
    }
}