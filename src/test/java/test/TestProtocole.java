package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.Carte;
import modele.Jeu;
import modele.Joueur;
import modele.Main;
import modele.TypeBot;
import reseau.Protocole;

import java.util.List;
import java.util.Map;
import java.util.Set;

import reseau.InfoSalon;

class TestProtocole {

    private Jeu creerJeuAvecSeries() {
        Jeu jeu = new Jeu();
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(1).ajouterCarte(new Carte(20));
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));
        return jeu;
    }

    private static final Set<String> CLES = Set.of("humains", "bots", "niveau");

    @Test
    void testCommandeEtDonnees() {
        String ligne = "CARTE 42";
        assertEquals("CARTE", Protocole.commande(ligne), "la commande de \"CARTE 42\" est CARTE");
        assertEquals("42", Protocole.donnees(ligne), "les données de \"CARTE 42\" sont 42");
    }

    @Test
    void testCommandeSansDonnees() {
        String ligne = "FIN_MANCHE";
        assertEquals("FIN_MANCHE", Protocole.commande(ligne), "sans espace, toute la ligne est la commande");
        assertEquals("", Protocole.donnees(ligne), "sans espace, il n'y a aucune donnée");
    }

    @Test
    void testEncoderMain() {
        Main main = new Main();
        main.ajouterCarte(new Carte(3));
        main.ajouterCarte(new Carte(15));
        main.ajouterCarte(new Carte(27));

        assertEquals("MAIN 3 15 27", Protocole.encoderMain(main), "une main de 3 cartes s'encode dans l'ordre");
    }

    @Test
    void testDecoderValeurs() {
        int[] valeurs = Protocole.decoderValeurs("3 15 27");
        assertEquals(3, valeurs.length, "3 nombres donnent un tableau de 3 cases");
        assertEquals(3, valeurs[0], "chaque valeur est bien décodée, dans l'ordre");
        assertEquals(15, valeurs[1], "chaque valeur est bien décodée, dans l'ordre");
        assertEquals(27, valeurs[2], "chaque valeur est bien décodée, dans l'ordre");
    }

    @Test
    void testDecoderValeursVide() {
        int[] valeurs = Protocole.decoderValeurs("");
        assertEquals(0, valeurs.length, "aucune donnée donne un tableau vide");
    }

    @Test
    void testAllerRetourMain() {
        // PRÉPARER : une main de 4 cartes
        Main main = new Main();
        main.ajouterCarte(new Carte(8));
        main.ajouterCarte(new Carte(42));
        main.ajouterCarte(new Carte(55));
        main.ajouterCarte(new Carte(104));

        // AGIR : le serveur encode… et le client décode
        String ligne = Protocole.encoderMain(main);
        int[] valeurs = Protocole.decoderValeurs(Protocole.donnees(ligne));

        // VÉRIFIER : on retrouve exactement la même main
        assertSame(valeurs.length, main.nombreDeCartes(), "l'aller-retour garde le nombre de cartes");
        boolean identiques = true;
        for (int i = 0; i < valeurs.length; i++) {
            if (valeurs[i] != main.getCarte(i).getValeur()) {
                identiques = false;
            }
        }
        assertTrue(identiques, "l'aller-retour redonne exactement les mêmes valeurs");
    }

    @Test
    void testAllerRetourSeries() {
        // PRÉPARER : séries 10, 20, 30, 40, puis une 2e carte sur la série 2
        Jeu jeu = creerJeuAvecSeries();
        jeu.getSerie(2).ajouterCarte(new Carte(35));
        
        // AGIR : encoder…
        String ligne = Protocole.encoderSeries(jeu);

        // VÉRIFIER l'encodage
        assertEquals("SERIES 10|20|30,35|40", ligne, "les séries s'encodent avec | entre elles et , dans une série");

        // AGIR : …puis décoder
        int[][] series = Protocole.decoderSeries(Protocole.donnees(ligne));

        assertEquals(4, series.length, "on retrouve 4 séries");
        assertEquals(2, series[2].length, "la série 2 a bien 2 cartes");
        assertEquals(30, series[2][0], "la série 2 contient 30 puis 35");
        assertEquals(35, series[2][1], "la série 2 contient 30 puis 35");
        assertEquals(1, series[0].length, "la série 0 contient seulement le 10");
        assertEquals(10, series[0][0], "la série 0 contient seulement le 10");
    }

    @Test
    void testAllerRetourScores() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("j1", false);
        Joueur j2 = new Joueur("j2", true, TypeBot.FACILE);
        Joueur j3 = new Joueur("j3", true, TypeBot.FACILE);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(10);
        j2.ajouterPoints(15);
        j3.ajouterPoints(30);

        j1.getPile().ajouterCarte(new Carte(25));

        String ligne = Protocole.encoderScores(jeu);

        assertEquals("SCORES 10,2|15,0|30,0", ligne, "Les scores s'encodent avec | entre eux et , entre les scores");

        int [][] scores = Protocole.decoderScores(Protocole.donnees(ligne));

        assertEquals(3, scores.length, "On retrouve 3 scores");
        assertEquals(2, scores[0].length, "Le socre de J1 contient son total et le total de la pile en cours");
        assertEquals(10, scores[0][0], "Le score 0 contient 10 points au total et 2 points au niveau de la pile");
        assertEquals(2, scores[0][1], "Le score 0 contient 10 points au total et 2 points au niveau de la pile");
    }

    @Test
    void testAllerRetourJoueur() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("j1", false);
        Joueur j2 = new Joueur("j2", true, TypeBot.FACILE);
        Joueur j3 = new Joueur("j3", true, TypeBot.FACILE);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        String ligne = Protocole.encoderJoueurs(jeu);
        assertEquals("JOUEURS j1;j2;j3", ligne, "Les joueurs s'encodent avec ; entre chaque joueur");

        String [] joueurs = Protocole.decoderJoueurs(Protocole.donnees(ligne));

        assertEquals(3, joueurs.length, "On retrouve 3 joueurs");
        assertEquals("j1", joueurs[0], "Le joueur 1 s'appelle j1");
    }

    @Test
    void testGetClassement() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("j1", false);
        Joueur j2 = new Joueur("j2", true, TypeBot.FACILE);
        Joueur j3 = new Joueur("j3", true, TypeBot.FACILE);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(50);
        j2.ajouterPoints(35);
        j3.ajouterPoints(75);

        String ligne = Protocole.encoderClassement(jeu);
        assertEquals("FIN_PARTIE 1;0;2", ligne, "Le classement s'encodent avec ; pour chaque joueur");

        int [] classement = Protocole.decoderClassement(Protocole.donnees(ligne));

        assertEquals(3, classement.length, "On retrouve tout nos joueurs dans le classement");
        assertEquals(1, classement[0], "Le premier est le joueur à la position 1");
    }

    @Test 
    void testDecoderSalonsVide() {
        List<InfoSalon> liste = Protocole.decoderSalons("");

        assertTrue(liste.isEmpty(), "aucun salon donne une liste vide");
    }

    @Test
    void testDecoderUnSalon() {
        List<InfoSalon> liste = Protocole.decoderSalons("1,1/2,0,MOYEN,66,non,non");

        assertEquals(1, liste.size());
        assertEquals(new InfoSalon(1, 1, 2, 0, TypeBot.MOYEN, 66, false, false), liste.get(0));
    }

    @Test
    void testDecoderDeuxSalons() {
        List<InfoSalon> liste = Protocole.decoderSalons("1,1/2,0,MOYEN,66,non,non;3,2/2,1,EXPERT,80,oui,oui");

        assertEquals(2, liste.size());

        InfoSalon second = liste.get(1);
        assertEquals(3, second.id());
        assertEquals(TypeBot.EXPERT, second.niveau());
        assertTrue(second.variante());
        assertTrue(second.prive());
    }

    @Test
    void testDecoderOptionsSimple() {
        Map<String, String> options = Protocole.decoderOptions("humains=2 bots=1", CLES);

        assertEquals(2, options.size());
        assertEquals("2", options.get("humains"), "");
        assertEquals("1", options.get("bots"));

    }

    @Test
    void testDecoderOptionsOrdreLibreEtEspaces() {
        Map<String, String> options = Protocole.decoderOptions("bots=1   humains=2", CLES);

        assertEquals(2, options.size());
        assertEquals("2", options.get("humains"));
        assertEquals("1", options.get("bots"));
    }

    @Test
    void testDecoderOptionsVide() {
        Map<String, String> options = Protocole.decoderOptions("", CLES);

        assertTrue(options.isEmpty(), "aucune options mise en place");
    }

    @Test
    void testDecoderOptionsMajuscules() {
        Map<String, String> options = Protocole.decoderOptions("HUMAINS=2", CLES);

        assertEquals(1, options.size());
        assertEquals("2", options.get("humains"));
    }

    @Test
    void testDecoderOptionsSansEgal() {
        assertThrows(IllegalArgumentException.class, () -> Protocole.decoderOptions("humains 2 bots 3", CLES));
    }

    @Test
    void testDecoderOptionsClevide() {
        assertThrows(IllegalArgumentException.class, () -> Protocole.decoderOptions("=2", CLES));
    }

    @Test
    void testDecoderOptionsValeurVide() {
        assertThrows(IllegalArgumentException.class, () -> Protocole.decoderOptions("humains=", CLES));
    }

    @Test
    void testDecoderOptionsCleInconnue() {
        assertThrows(IllegalArgumentException.class, () -> Protocole.decoderOptions("humain=2", CLES));
    }

    @Test
    void testDecoderOptionsCleEnDouble() {
        assertThrows(IllegalArgumentException.class, () -> Protocole.decoderOptions("humains=2 humains=3", CLES));
    }

    @Test
    void testDecoderSalonAncienServeur() {
        List<InfoSalon> liste = Protocole.decoderSalons("1,1/2,0,MOYEN,66,non");

        assertFalse(liste.get(0).prive());
    }
}