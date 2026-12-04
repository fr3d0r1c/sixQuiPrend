package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import reseau.FiltreChat;
import reseau.LecteurLignes;
import reseau.LigneTropLongueException;
import reseau.Protocole;

public class TestLecteurLignes {
    private LecteurLignes lecteur(String texte, int limite) {
        return new LecteurLignes(new ByteArrayInputStream(texte.getBytes(StandardCharsets.UTF_8)), limite);
    }

    @Test
    void testDeuxLignes() throws IOException {
        LecteurLignes l = lecteur("NOM fredo\nCARTE 5\n", 1024);
        assertEquals("NOM fredo", l.lireLigne());
        assertEquals("CARTE 5", l.lireLigne());
        assertNull(l.lireLigne());
    }

    @Test
    void testUnOctetDeTrop() {
        LecteurLignes l = lecteur("a".repeat(11) + "\n", 10);
        assertThrows(LigneTropLongueException.class, () -> l.lireLigne());
    }

    @Test 
    void testRetourChariot() throws IOException {
        LecteurLignes l = lecteur("NOM fredo\r\n", 1024);
        assertEquals("NOM fredo", l.lireLigne());
    }

    @Test 
    void testAccentsEtEmojis() throws IOException {
        LecteurLignes l = lecteur("CHAT bien joué 🎉\n", 1024);
        assertEquals("CHAT bien joué 🎉", l.lireLigne());
    }

    @Test
    void testDerniereLigneSansRetour() throws IOException {
        LecteurLignes l = lecteur("QUITTER", 100);
        assertEquals("QUITTER", l.lireLigne());
        assertNull(l.lireLigne());
    }

    @Test 
    void testExactementLaLimite() throws IOException {
        LecteurLignes l = lecteur("a".repeat(10) + "\n", 10);
        assertDoesNotThrow(() -> l.lireLigne());
    }

    @Test
    void testMargeDuChat() {
        assertTrue(Protocole.LONGUEUR_MAX_LIGNE >= "CHAT ".length() + 4 * FiltreChat.LONGUEUR_MAX);
    }
}
