package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.*;

class TestHistorique {

    @Test
    void testAjouterPose() {
        Historique historique = new Historique();

        historique.ajouterPose("Bot 1", 47);
        assertEquals(1, historique.taille(), "On retrouve 1 ligne dans l'historique");
        assertEquals("Bot 1 pose 47", historique.getLigne(0), "On retrouve bien le bon format");
    }

    @Test 
    void testRamassage() {
        Historique historique = new Historique();

        historique.ajouterRamassage("Moi", 5);
        assertTrue(historique.getLigne(0).contains("Moi"), "La ligne contient moi et 5");
        assertTrue(historique.getLigne(0).contains("5"), "La ligne contient moi et 5");
    }

    @Test 
    void testTailleMax() {
        Historique historique = new Historique();

        for (int i = 1; i <= Historique.TAILLE_MAX + 10; i++) {
            historique.ajouterPose("Moi", i);
        }
        assertEquals(Historique.TAILLE_MAX, historique.taille(), "On retrouve " + Historique.TAILLE_MAX +  " lignes de pose");

        historique.ajouterRamassage("Moi", 5);
        assertEquals("Moi pose 12", historique.getLigne(0), "getLigne(0) n'est plus la pose du 1 : c'est celle de 12");
        assertEquals("Moi ramasse 5 🐮", historique.getLigne(Historique.TAILLE_MAX - 1), "La dernière ligne est la ligne de ramassage");
    }

    @Test 
    void testNouveauTour() {
        Historique historique = new Historique();

        historique.ajouterNouveauTour(3);

        assertEquals(1, historique.taille(), "On retrouve 1 seule ligne dans l'historique");
        assertTrue(historique.getLigne(0).contains("Tour 3"), "La ligne contient Tour 3");
    }

    @Test
    void testVider() {
        Historique historique = new Historique();

        for (int i = 1; i <= Historique.TAILLE_MAX + 10; i++) {
            historique.ajouterPose("Moi", i);
        }
        assertEquals(Historique.TAILLE_MAX, historique.taille(), "Avant vider(), On retrouve " + Historique.TAILLE_MAX +  " lignes de pose");

        historique.vider();
        assertEquals(0, historique.taille(), "Après vider, on retrouve plus de ligne");
    }

    @Test
    void testMessage() {
        Historique historique = new Historique();

        historique.ajouterMessage("alice", "bien joué !");

        assertEquals(1, historique.taille(), "un message ajoute une ligne");
        assertTrue(historique.getLigne(0).contains("alice"), "la ligne contient le nom de l'auteur");
        assertTrue(historique.getLigne(0).contains("bien joué !"), "la ligne contient le texte du message");
    }
}
