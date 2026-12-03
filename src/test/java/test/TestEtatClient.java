package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import client.EtatClient;

class TestEtatClient {
    
    @Test
    void testDebutDePartie() {
        EtatClient etat = new EtatClient();

        etat.traiter("BIENVENUE 1");
        etat.traiter("JOUEURS Fred;Alice;Bot 1");
        etat.traiter("SERIES 10|22,30|45|90");
        etat.traiter("MAIN 3 15 27");
        etat.traiter("A_TOI_DE_JOUER");

        assertEquals(1, etat.getMaPosition(), "ma position est celle du BIENVENUE");
        assertEquals("Alice", etat.getNoms()[1], "le joueur 1 s'appelle Alice");
        assertEquals(2, etat.getSerie(1).nombreDeCartes(), "la série 1 a 2 cartes");
        assertEquals(3, etat.getMaMain().nombreDeCartes(), "la main a 3 cartes");
        assertEquals(3, etat.getMaMain().getCarte(0).getValeur(), "la 1re carte de la main est le 3");
        assertEquals(30, etat.getSerie(1).getCarte(1).getValeur(), "la 2e carte de la série 1 est le 30");
        assertTrue(etat.estMonTour(), "c'est à moi de jouer");
    }

    @Test
    void testDeuxiemeMain() {
        EtatClient etat = new EtatClient();
        etat.traiter("MAIN 3 15 27");
        etat.traiter("MAIN 40 50"); 

        assertEquals(2, etat.getMaMain().nombreDeCartes(), "la 2e main remplace la 1re");
        assertEquals(40, etat.getMaMain().getCarte(0).getValeur(), "la main commence par le 40");
    }

    @Test
    void testChoixDeSerie() {
        EtatClient etat = new EtatClient();

        // c'est moi qui dois choisir
        etat.traiter("CHOISIS_SERIE");
        assertTrue(etat.doisChoisirSerie(), "après CHOISIS_SERIE, je dois choisir");
        etat.aChoisiUneSerie();
        assertFalse(etat.doisChoisirSerie(), "après mon choix, je n'ai plus à choisir");

        // c'est un autre joueur qui choisit
        etat.traiter("ATTENTE_SERIE 2");
        assertEquals(2, etat.getQuiChoisit(), "le joueur 2 est en train de choisir");
        etat.traiter("A_TOI_DE_JOUER");
        assertEquals(-1, etat.getQuiChoisit(), "au tour suivant, plus personne ne choisit");
    }

    @Test
    void testPoseur() {
        EtatClient etat = new EtatClient();
        etat.traiter("POSE 2 47");
        etat.traiter("POSE 0 85");

        assertEquals(2, etat.getPoseur(47), "le 47 a été posé par le joueur 2");
        assertEquals(0, etat.getPoseur(85), "le 85 a été posé par le joueur 0");
        assertEquals(-1, etat.getPoseur(12), "le 12 n'a pas été posé à ce tour");

        // le tour suivant commence : les anciennes poses sont oubliées
        etat.traiter("A_TOI_DE_JOUER");
        etat.traiter("POSE 1 20");
        assertEquals(-1, etat.getPoseur(47), "le 47 n'est plus une carte récente");
        assertEquals(1, etat.getPoseur(20), "le 20 a été posé par le joueur 1");
    }

    @Test
    void testRejouer() {
        EtatClient etat = new EtatClient();
        etat.traiter("BIENVENUE 0");
        etat.traiter("FIN_PARTIE 1;0");
        assertNotNull(etat.getClassement(), "après FIN_PARTIE, le classement est connu");
        etat.traiter("NOUVELLE_PARTIE");
        assertNull(etat.getClassement(), "Le classement est reinitialisé");
        assertEquals(0, etat.getMaPosition(), "La position est conservée");
    }

    @Test 
    void testRamassePourMoi() {
        EtatClient etat = new EtatClient();
        etat.traiter("BIENVENUE 1");
        etat.traiter("CHOISIS_SERIE");
        assertTrue(etat.doisChoisirSerie(), "après CHOISIS_SERIE, je dois choisir");

        etat.traiter("RAMASSE 0 5");

        assertTrue(etat.doisChoisirSerie(), "un autre joueur ramasse : je dois toujours choisir");

        etat.traiter("RAMASSE 1 3");

        assertFalse(etat.doisChoisirSerie(), "ma série est ramassée : je n'ai plus à choisir");
    }

    @Test
    void testJeton() {
        EtatClient etat = new EtatClient();

        assertNull(etat.getJeton(), "avant JETON, le client n'a pas de jeton");

        etat.traiter("JETON 3f2b9c1e-8a4d-4f6b");

        assertEquals("3f2b9c1e-8a4d-4f6b", etat.getJeton(), "le jeton reçu est mémorisé tel quel");
    }

    @Test
    void testSalons() {
        EtatClient etat = new EtatClient();
        etat.traiter("SALONS 1,1/2,0,MOYEN,66,non;3,2/2,1,EXPERT,80,oui");
        assertEquals(2, etat.getSalons().size());
        etat.traiter("SALONS");                  // le serveur envoie SALONS tout seul quand il n'y a plus de salon
        assertTrue(etat.getSalons().isEmpty());
    }

    @Test
    void testSalon() {
        EtatClient etat = new EtatClient();
        etat.traiter("SALON 3");
        assertEquals(3, etat.getNumeroSalon());
    }

    @Test
    void testHallRemetAZero() {
        EtatClient etat = new EtatClient();
        // on simule une partie en cours
        etat.traiter("SALON 2");
        etat.traiter("BIENVENUE 1");
        etat.traiter("JETON abc");
        etat.traiter("MAIN 5 12 33");
        etat.traiter("A_TOI_DE_JOUER");

        etat.traiter("HALL");

        assertNull(etat.getJeton());                         // plus de jeton
        assertEquals(-1, etat.getNumeroSalon());
        assertFalse(etat.estMonTour());                        // ce n'est plus son tour
        assertEquals(0, etat.getMaMain().nombreDeCartes());
    }
}
