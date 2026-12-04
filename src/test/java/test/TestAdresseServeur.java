package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import client.AdresseServeur;

public class TestAdresseServeur {

    @Test
    void testSansPortSansTls() {
        AdresseServeur a = AdresseServeur.lire("localhost", false);
        assertEquals(new AdresseServeur("localhost", 5555, false), a);
    }

    @Test
    void testSansPortAvecTls() {
        AdresseServeur a = AdresseServeur.lire("homelab.xxx.ts.net", true);
        assertEquals(8443, a.port());          // le port TLS par défaut
        assertTrue(a.tls());                  // la connexion est bien en TLS
    }

    @Test
    void testAvecPortEtEspaces() {
        AdresseServeur a = AdresseServeur.lire(" 100.114.54.57:10000 ", true);
        assertEquals("100.114.54.57", a.hote());          // sans les espaces
        assertEquals(10000, a.port());
    }

    @Test
    void testPortPasUnNombre() {
        assertThrows(NumberFormatException.class, () -> AdresseServeur.lire("hote:abc", false));
    }

    @Test
    void testPortHorsLimites() {
        assertThrows(IllegalArgumentException.class, () -> AdresseServeur.lire("hote:70000", false));
    }
}