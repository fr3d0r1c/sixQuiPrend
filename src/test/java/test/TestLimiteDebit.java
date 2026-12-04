package test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import reseau.LimiteDebit;

public class TestLimiteDebit {
    
    // vide complètement le seau : consomme tous les jetons disponibles
    private void vider(LimiteDebit limite) {
        while (limite.autoriser()) {
            // rien : on consomme jusqu'à ce que ce soit refusé
        }
    }

    @Test
    void testRafale() {
        long[] temps = {0};
        LimiteDebit limite = new LimiteDebit(10, 5, () -> temps[0]);

        for (int i = 0; i < 10; i++) {
            assertTrue(limite.autoriser(), "le message " + (i + 1) + " de la rafale doit passer");
        }
        assertFalse(limite.autoriser());     // le 11e est refusé
    }

    @Test
    void testRemplissage() {
        long[] temps = {0};
        LimiteDebit limite = new LimiteDebit(10, 5, () -> temps[0]);
        vider(limite);

        temps[0] += 1_000;                   // une seconde plus tard

        for (int i = 0; i < 5; i++) {
            assertTrue(limite.autoriser());
        }
        assertFalse(limite.autoriser());     // le 6e est refusé
    }

    @Test
    void testPlafond() {
        long[] temps = {0};
        LimiteDebit limite = new LimiteDebit(10, 5, () -> temps[0]);
        vider(limite);

        temps[0] += 10_000;                  // 10 secondes : 50 jetons gagnés en théorie…

        int passes = 0;
        while (limite.autoriser()) {
            passes++;
        }
        assertEquals(10, passes);             // …mais jamais plus que la capacité
    }

    @Test
    void testDemiJeton() {
        long[] temps = {0};
        LimiteDebit limite = new LimiteDebit(10, 5, () -> temps[0]);
        vider(limite);

        temps[0] += 100;                     // 100 ms : 0,5 jeton
        assertFalse(limite.autoriser());

        temps[0] += 100;                     // 200 ms au total : 0,5 + 0,5 = 1 jeton
        assertTrue(limite.autoriser());
    }
}
