package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.*;
import modele.*;

public class TestJeu {

    @Test
    void testConstructeur1() {
        Jeu jeu = new Jeu();
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(1).ajouterCarte(new Carte(20));
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));
        assertTrue(jeu.trouverSerie(new Carte(22)) == 1,
                    "une carte de valeur 22 va dans la série de dernière carte 20");
    }

    @Test
    void testConstructeur2() {
        Jeu jeu = new Jeu();
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(1).ajouterCarte(new Carte(20));
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));
        assertTrue(jeu.trouverSerie(new Carte(5)) == -1,
                "une carte de valeur 5 va dans aucune série");
    }

    @Test
    void testConstructeur3() {
        Jeu jeu = new Jeu();
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(1).ajouterCarte(new Carte(20));
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));
        assertTrue(jeu.trouverSerie(new Carte(99)) == 3,
                "une carte de valeur 99 va dans la série avec comme dernière carte 40");
    }

    @Test
    void testConstructeur4() {
        Jeu jeu = new Jeu();
        Joueur joueur = new Joueur("Arthur", false);
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(0).ajouterCarte(new Carte(11));
        jeu.getSerie(0).ajouterCarte(new Carte(12));

        int tetes = jeu.ramasserSerie(0, joueur, new Carte(50));

        assertTrue(tetes == 9, "ramasserSerie renvoie le nombre de têtes ramassées");
        assertTrue(joueur.getPile().calculPoints() == 9, "les cartes ramassées sont dans la pile du joueur");
        assertTrue(jeu.getSerie(0).nombreDeCartes() == 1, "la série ne contient plus que la carte jouée");
    }

    @Test
    void testConstructeur5() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);

        j1.ajouterPoints(0);
        j2.ajouterPoints(0);

        assertTrue(jeu.estFinie() == false, "la partie n'est pas finie au début (0 et 0)");

    }

    @Test
    void testConstructeur6() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);

        j1.ajouterPoints(67);
        j2.ajouterPoints(10);

        assertTrue(jeu.estFinie() == true, "la partie est terminée à 67 (67 et 10)");

    }

    @Test
    void testConstructeur7() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);

        j1.ajouterPoints(66);
        j2.ajouterPoints(10);

        assertTrue(jeu.estFinie() == false, "la partie n'est pas finie à 66 (66 et 10)");
    }

    @Test
    void testConstructeur8() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);

        j1.ajouterPoints(10);
        j2.ajouterPoints(80);

        assertTrue(jeu.estFinie() == true, "la partie est terminée pour le second joueur (10 et 80)");

    }

    @Test
    void testConstructeur9() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot", true);
        Joueur j3 = new Joueur("Bot2", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(30);
        j2.ajouterPoints(10);
        j3.ajouterPoints(20);

        assertTrue(jeu.trouverGagnant() == j2, "le vainqueur est j2");
    }

    @Test
    void testConstructeur10() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot", true);
        Joueur j3 = new Joueur("Bot2", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(30);
        j2.ajouterPoints(20);
        j3.ajouterPoints(10);

        assertTrue(jeu.trouverGagnant() == j3, "le vainqueur est j3");
    }

    @Test
    void testConstructeur11() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot", true);
        Joueur j3 = new Joueur("Bot2", true);

        CarteJouee[] cartesJouees = new CarteJouee[3];
        cartesJouees[0] = new CarteJouee(new Carte(50), j1);
        cartesJouees[1] = new CarteJouee(new Carte(10), j2);
        cartesJouees[2] = new CarteJouee(new Carte(30), j3);

        jeu.ordonnerCartesJouees(cartesJouees);

        // 3. Les cartes sont dans l'ordre croissant
        assertTrue(cartesJouees[0].getCarte().getValeur() == 10, "la plus petite carte (10) joue en premier");
        assertTrue(cartesJouees[1].getCarte().getValeur() == 30, "la carte 30 joue en deuxième");
        assertTrue(cartesJouees[2].getCarte().getValeur() == 50, "la plus grande carte (50) joue en dernier");

        // 4. Chaque carte est restée avec son joueur
        assertTrue(cartesJouees[0].getJoueur() == j2, "la carte 10 appartient toujours à j2");
        assertTrue(cartesJouees[1].getJoueur() == j3, "la carte 30 appartient toujours à j3");
        assertTrue(cartesJouees[2].getJoueur() == j1, "la carte 50 appartient toujours à j1");

    }

    @Test
    void testConstructeur12() {
        Jeu jeu = new Jeu();
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
         bot.getMain().ajouterCarte(new Carte(10));
        bot.getMain().ajouterCarte(new Carte(11));
        bot.getMain().ajouterCarte(new Carte(12));

        Carte carteJouee = jeu.choisirCarteBot(bot);

        assertTrue(carteJouee.getValeur() == 10, "le bot FACILE joue sa plus petite carte");
        assertTrue(bot.getMain().nombreDeCartes() == 2, "la carte jouée a été retirée de la main");
    }

    @Test
    void testConstructeur13() {
        Jeu jeu = new Jeu();
        boolean toujoursValide = true;

        for (int essai = 0; essai < 100; essai++) {
            Joueur bot = new Joueur("Bot", true, TypeBot.ALEATOIRE);
            bot.getMain().ajouterCarte(new Carte(10));
            bot.getMain().ajouterCarte(new Carte(11));
            bot.getMain().ajouterCarte(new Carte(12));

            Carte carteJouee = jeu.choisirCarteBot(bot);

            if (carteJouee == null) {
                toujoursValide = false;
            } else {
                int v = carteJouee.getValeur();
                if (v != 10 && v != 11 && v != 12) {
                    toujoursValide = false;
                }
            }
            if (bot.getMain().nombreDeCartes() != 2) {
                toujoursValide = false;
            }
        }

        assertTrue(toujoursValide, "sur 100 essais, le bot ALEATOIRE joue toujours une carte de sa main");
    }

    @Test
    void testConstructeur14() {
        Jeu jeu = new Jeu();
        boolean toujoursValide = true;
        Joueur bot = new Joueur("Bot", true);

        for (int essai = 0; essai < 100; essai++) {

            int choix = jeu.choisirSerieBot(bot);

            if (choix < 0 || choix > 3 ) {
                toujoursValide = false; 
            }
        }

        assertTrue(toujoursValide, "sur 100 essais, le joueur choisit toujours une série de 0 à 3.");
    }

    @Test
    void testConstructeur15() {
        Jeu jeu = new Jeu();
        jeu.ajouterJoueur(new Joueur("Claude", false));
        jeu.ajouterJoueur(new Joueur("Bot1", true));
        jeu.ajouterJoueur(new Joueur("Bot2", true));

        jeu.preparerManche();
        
        boolean seriesOk = true;
        for (int i = 0; i < 4; i++) {
            if (jeu.getSerie(i).nombreDeCartes() != 1) {
                seriesOk = false;
            }
        }
        assertTrue(seriesOk, "chaque série commence avec une seule carte");

        boolean mainsOk = true;
        boolean mainsTriees = true;
        for (int i = 0; i < 3; i++) {
            Main main = jeu.getJoueur(i).getMain();
            if (main.nombreDeCartes() != 10) {
                mainsOk = false;
            }
            for (int c = 0; c < main.nombreDeCartes() - 1; c++) {
                if (main.getCarte(c).getValeur() > main.getCarte(c+1).getValeur()) {
                    mainsTriees = false;
                }
            }
        }
        assertTrue(mainsOk, "chaque joueur reçoit 10 cartes");
        assertTrue(mainsTriees, "la main de chaque joueur est triée");

        assertTrue(jeu.getPioche().nombreCartesDisponibles() == 70,
                "la pioche a perdu les 34 cartes distribuées");
    }

    @Test
    void testPreparerMancheDeuxFois() {
        Jeu jeu = new Jeu();
        Joueur humain = new Joueur("Claude", false);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(new Joueur("Bot1", true));
        jeu.ajouterJoueur(new Joueur("Bot2", true));

        jeu.preparerManche();
        boolean attente = jeu.jouerTour(humain, humain.getMain().prendreUneCarte(0));
        if (attente == true) {
            jeu.choisirSerieHumain(0);
        }
        jeu.preparerManche();
        
        boolean seriesOk = true;
        for (int i = 0; i < 4; i++) {
            if (jeu.getSerie(i).nombreDeCartes() != 1) {
                seriesOk = false;
            }
        }
        assertTrue(seriesOk, "après une 2e préparation, chaque série ne contient toujours qu'une carte");
        assertTrue(jeu.getDernierTour() == null, "Une nouvelle manche efface le dernier tour.");
    }

    @Test
    void testPoserCarteBotCasNormal() {
        Jeu jeu = new Jeu();
        Joueur bot = new Joueur("Bot", true, TypeBot.ALEATOIRE);

        jeu.ajouterJoueur(bot);

        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(1).ajouterCarte(new Carte(20));
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));

        jeu.poserCarte(new CarteJouee(new Carte(22), bot));

        assertTrue(jeu.getSerie(1).nombreDeCartes() == 2, "la carte 22 s'ajoute à la série de dernière carte 20");
        assertTrue(jeu.getSerie(1).derniereCarte().getValeur() == 22, "22 est maintenant la dernière carte de la série");
        assertTrue(bot.getPile().calculPoints() == 0, "le bot n'a rien ramassé");
    }

    @Test
    void testPoserCarteBotSixiemeCarte() {
        // 1. PRÉPARER : la série 1 contient déjà 5 cartes
        Jeu jeu = new Jeu();
        Joueur bot = new Joueur("Bot", true, TypeBot.ALEATOIRE);
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        for (int v = 16; v <= 20; v++) {
            jeu.getSerie(1).ajouterCarte(new Carte(v));
        }
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));

        // 2. AGIR
        jeu.poserCarte(new CarteJouee(new Carte(22), bot));

        // 3. VÉRIFIER
        assertTrue(jeu.getSerie(1).nombreDeCartes() == 1, "après la 6e carte, la série ne contient plus que la 22");
        assertTrue(jeu.getSerie(1).derniereCarte().getValeur() == 22, "la 22 démarre la nouvelle série");
        assertTrue(bot.getPile().calculPoints() > 0, "le bot a ramassé les 5 cartes");
    }

    @Test
    void testPoserCarteBotCarteTropPetite() {
        // 1. PRÉPARER
        Jeu jeu = new Jeu();
        Joueur bot = new Joueur("Bot", true, TypeBot.ALEATOIRE);
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(1).ajouterCarte(new Carte(20));
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));

        // 2. AGIR
        jeu.poserCarte(new CarteJouee(new Carte(5), bot));

        // 3. VÉRIFIER
        // On ne sait pas QUELLE série le bot a ramassée : on la cherche
        boolean trouvee = false;
        for (int i = 0; i < 4; i++) {
            Serie s = jeu.getSerie(i);
            if (s.nombreDeCartes() == 1 && s.derniereCarte().getValeur() == 5) {
                trouvee = true;
            }
        }
        assertTrue(trouvee, "la carte 5 a démarré une nouvelle série");
        assertTrue(bot.getPile().calculPoints() > 0, "le bot a ramassé une série");
    }

    @Test
    void testTerminerManche() {
        Jeu jeu = new Jeu();
        Joueur bot1 = new Joueur("Bot1", true, TypeBot.FACILE);
        Joueur bot2 = new Joueur("Bot2", true, TypeBot.FACILE);
        jeu.ajouterJoueur(bot1);
        jeu.ajouterJoueur(bot2);

        bot1.ajouterPoints(10);
        bot1.getPile().ajouterCarte(new Carte(10));
        bot1.getPile().ajouterCarte(new Carte(11));
        bot1.getPile().ajouterCarte(new Carte(12));

        jeu.terminerManche();

        assertTrue(bot1.getNombreDePoints() == 19, "les points de la pile s'ajoutent au score (10+3+5+1 = 19)");
        assertTrue(bot1.getPile().calculPoints() == 0, "la pile est vidée après la manche");
        assertTrue(bot2.getNombreDePoints() == 0, "une pile vide n'ajoute aucun point");
    }

    @Test
    void testJouerPartieAutomatique() {
        Jeu jeu = new Jeu();
        boolean quelqunQuiDepasse = false;
        
        Joueur bot1 = new Joueur("Bot1", true, TypeBot.FACILE);
        Joueur bot2 = new Joueur("Bot2", true, TypeBot.ALEATOIRE);
        Joueur bot3 = new Joueur("Bot3", true, TypeBot.FACILE);
        Joueur bot4 = new Joueur("Bot4", true, TypeBot.ALEATOIRE);
        jeu.ajouterJoueur(bot1);
        jeu.ajouterJoueur(bot2);
        jeu.ajouterJoueur(bot3);
        jeu.ajouterJoueur(bot4);

        jeu.jouerPartieAutomatique();

        for (int i = 0; i < jeu.getNombreJoueurs(); i++) {
            if (jeu.getJoueur(i).getNombreDePoints() > OptionsPartie.SEUIL_DEFAUT) {
                quelqunQuiDepasse = true;
            }
        }

        assertTrue(jeu.estFinie() == true, "La partie est finie");
        assertTrue(quelqunQuiDepasse, "au moins un joueur a dépassé 66 points");
        assertTrue(jeu.trouverGagnant() != null, "Le gagnant n'est pas null");
    }

    @Test
    void testEstEgalite1() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot1", true);
        Joueur j3 = new Joueur("Bot2", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(10);
        j2.ajouterPoints(20);
        j3.ajouterPoints(30);

        jeu.estEgalite();

        assertTrue(jeu.estEgalite() == false, "Un seul gagnant");
    }

    @Test
    void testEstEgalite2() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot1", true);
        Joueur j3 = new Joueur("Bot2", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(10);
        j2.ajouterPoints(10);
        j3.ajouterPoints(30);

        jeu.estEgalite();

        assertTrue(jeu.estEgalite() == true, "égalité entre les deux premiers");
    }

    @Test
    void testEstEgalite3() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot1", true);
        Joueur j3 = new Joueur("Bot2", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(30);
        j2.ajouterPoints(10);
        j3.ajouterPoints(10);

        jeu.estEgalite();

        assertTrue(jeu.estEgalite() == true, "égalité qui ne concerne pas le premier joueur");
    }

    @Test
    void testEstEgalite4() {
        Jeu jeu = new Jeu();
        Joueur j1 = new Joueur("Claude", false);
        Joueur j2 = new Joueur("Bot1", true);
        Joueur j3 = new Joueur("Bot2", true);
        jeu.ajouterJoueur(j1);
        jeu.ajouterJoueur(j2);
        jeu.ajouterJoueur(j3);

        j1.ajouterPoints(10);
        j2.ajouterPoints(20);
        j3.ajouterPoints(20);

        jeu.estEgalite();

        assertTrue(jeu.estEgalite() == false, "égalité mais pas pour la première place");
    }

    private Jeu creerJeuAvecSeries() {
        Jeu jeu = new Jeu();
        jeu.getSerie(0).ajouterCarte(new Carte(10));
        jeu.getSerie(1).ajouterCarte(new Carte(20));
        jeu.getSerie(2).ajouterCarte(new Carte(30));
        jeu.getSerie(3).ajouterCarte(new Carte(40));
        return jeu;
    }

    @Test
    void testBotMoyenEcartMinimal() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur bot = new Joueur("Bot", true, TypeBot.MOYEN);
        bot.getMain().ajouterCarte(new Carte(23));
        bot.getMain().ajouterCarte(new Carte(35));
        bot.getMain().ajouterCarte(new Carte(49));

        Carte carteJouee = jeu.choisirCarteBot(bot);

        assertTrue(carteJouee.getValeur() == 23, "le bot MOYEN joue la carte la plus proche d'une série (23 sur 20)");
        assertTrue(bot.getMain().nombreDeCartes() == 2, "la carte jouée a été retirée de la main");
    }

    @Test
    void testBotMoyenCarteTropPetite() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur bot = new Joueur("Bot", true, TypeBot.MOYEN);
        bot.getMain().ajouterCarte(new Carte(5));
        bot.getMain().ajouterCarte(new Carte(45));

        Carte carteJouee = jeu.choisirCarteBot(bot);

        assertTrue(carteJouee.getValeur() == 45, "le bot MOYEN évite la carte trop petite");
    }

    @Test
    void testBotMoyenEviteSixiemeCarte() {
        Jeu jeu = creerJeuAvecSeries();  
        jeu.getSerie(1).vider();
        for (int v = 16; v <= 20; v++) {
            jeu.getSerie(1).ajouterCarte(new Carte(v));
        }

        Joueur bot = new Joueur("Bot", true, TypeBot.MOYEN);
        bot.getMain().ajouterCarte(new Carte(22));
        bot.getMain().ajouterCarte(new Carte(48));

        Carte carteJouee = jeu.choisirCarteBot(bot);

        assertTrue(carteJouee.getValeur() == 48, "le bot MOYEN écarte une carte qui serait la 6ème");
    }

    @Test
    void testBotMoyenSituDangeureuse() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur bot = new Joueur("Bot", true, TypeBot.MOYEN);
        bot.getMain().ajouterCarte(new Carte(3));
        bot.getMain().ajouterCarte(new Carte(7));
        bot.getMain().ajouterCarte(new Carte(9));

        Carte carteJouee = jeu.choisirCarteBot(bot);

        assertTrue(carteJouee.getValeur() == 3, "si toutes ses cartes sont dangereuses, le bot MOYEN joue la plus petite");
    }

    @Test
    void testBotMoyenRamasseSerieMoinsChereEnDernier() {
        Jeu jeu = new Jeu();
        jeu.getSerie(0).ajouterCarte(new Carte(55));
        jeu.getSerie(1).ajouterCarte(new Carte(10));
        jeu.getSerie(2).ajouterCarte(new Carte(11));
        jeu.getSerie(2).ajouterCarte(new Carte(13));

        Joueur bot = new Joueur("Bot", true, TypeBot.MOYEN);

        int serieChoisie = jeu.choisirSerieBot(bot);

        assertTrue(serieChoisie == 3, "le bot MOYEN ramasse la série la moins chère (la dernière, 1 tête)");
    }

    @Test
    void testBotMoyenRamasseSerieMoinsChereEnPremier() {
        Jeu jeu = new Jeu();
        jeu.getSerie(0).ajouterCarte(new Carte(13));
        jeu.getSerie(1).ajouterCarte(new Carte(10));
        jeu.getSerie(2).ajouterCarte(new Carte(11));
        jeu.getSerie(3).ajouterCarte(new Carte(55));

        Joueur bot = new Joueur("Bot", true, TypeBot.MOYEN);

        int serieChoisie = jeu.choisirSerieBot(bot);

        assertTrue(serieChoisie == 0, "le bot MOYEN ramasse la série la moins chère (la première, 1 tête)");
    }

    @Test
    void testBotDifficileSixiemeCarteMoinsChere() {
        Jeu jeu = creerJeuAvecSeries();

        // Série 1 : 5 cartes jusqu'à 20, CHÈRE (5 + 2 + 1 + 1 + 3 = 12 têtes)
        jeu.getSerie(1).vider();
        jeu.getSerie(1).ajouterCarte(new Carte(11));   // 5 têtes
        jeu.getSerie(1).ajouterCarte(new Carte(15));   // 2 têtes
        jeu.getSerie(1).ajouterCarte(new Carte(18));   // 1 tête
        jeu.getSerie(1).ajouterCarte(new Carte(19));   // 1 tête
        jeu.getSerie(1).ajouterCarte(new Carte(20));   // 3 têtes

        // Série 3 : 5 cartes jusqu'à 40, MOINS CHÈRE (1 + 1 + 1 + 1 + 3 = 7 têtes)
        jeu.getSerie(3).vider();
        for (int v = 36; v <= 40; v++) {
            jeu.getSerie(3).ajouterCarte(new Carte(v));
        }

        Joueur bot = new Joueur("Bot", true, TypeBot.DIFFICILE);
        bot.getMain().ajouterCarte(new Carte(25));
        bot.getMain().ajouterCarte(new Carte(45));

        Carte carteJouee = jeu.choisirCarteBot(bot);

        assertTrue(carteJouee.getValeur() == 45, "le bot DIFFICILE choisit la 6e carte qui coûte le moins de têtes");
    }

    @Test
    void testBotDifficileCarteLaPlusSure() {
        Jeu jeu = creerJeuAvecSeries();

        jeu.getSerie(1).vider();
        for (int v = 17; v <= 20; v++) {
            jeu.getSerie(1).ajouterCarte(new Carte(v));
        }

        Joueur bot = new Joueur("Bot", true, TypeBot.DIFFICILE);
        bot.getMain().ajouterCarte(new Carte(23));
        bot.getMain().ajouterCarte(new Carte(48));

        Carte carteJouee = jeu.choisirCarteBot(bot);

        assertTrue(carteJouee.getValeur() == 48, "le bot DIFFICILE choisit la carte qui comporte le moins de risque");
    }

    @Test
    void testCreerStrategie() {
        assertTrue(TypeBot.ALEATOIRE.creerStrategie() instanceof BotAleatoire, "ALEATOIRE crée un BotAleatoire");
        assertTrue(TypeBot.FACILE.creerStrategie() instanceof BotFacile, "FACILE crée un BotFacile");
        assertTrue(TypeBot.MOYEN.creerStrategie() instanceof BotMoyen, "MOYEN crée un BotMoyen");
        assertTrue(TypeBot.DIFFICILE.creerStrategie() instanceof BotDifficile, "DIFFICILE crée un BotDifficile");
        assertTrue(TypeBot.EXPERT.creerStrategie() instanceof BotExpert, "EXPERT crée un BotExpert");
    }

    @Test
    void testJouerTour() {
        // PRÉPARER : un humain et un bot, une manche préparée
        Jeu jeu = new Jeu();
        Joueur humain = new Joueur("Humain", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);
        jeu.preparerManche();

        Carte carte = humain.getMain().prendreUneCarte(0);

        boolean attente = jeu.jouerTour(humain, carte);
        if (attente == true) {
            jeu.choisirSerieHumain(0);
        }

        int total = jeu.getSerie(0).nombreDeCartes()
        + jeu.getSerie(1).nombreDeCartes()
        + jeu.getSerie(2).nombreDeCartes()
        + jeu.getSerie(3).nombreDeCartes()
        + humain.getPile().nombreDeCartes()
        + bot.getPile().nombreDeCartes();

        assertTrue(humain.getMain().nombreDeCartes() == 9, "l'humain a 9 cartes après un tour");
        assertTrue(bot.getMain().nombreDeCartes() == 9, "le bot a aussi joué une carte");
        assertTrue(total == 6, "les cartes jouées sont placées ou ramassées dans une série");
        assertTrue(jeu.getDernierTour().length == 2, "Apres un tour, il y a deux cartes");

        CarteJouee[] tour = jeu.getDernierTour();
        assertTrue(tour[0].getCarte().getValeur() < tour[1].getCarte().getValeur(), "les cartes du dernier tour sont triées par ordre croissant");
    }

    @Test
    void testJouerTourAttendChoixSerie() {
        // PRÉPARER : séries 10, 20, 30, 40
        Jeu jeu = creerJeuAvecSeries();
        Joueur humain = new Joueur("Humain", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);
        bot.getMain().ajouterCarte(new Carte(50));

        // AGIR 1 : l'humain joue le 5, trop petit pour toutes les séries
        boolean attente = jeu.jouerTour(humain, new Carte(5));

        // VÉRIFIER 1 : le jeu attend, et le 50 du bot n'est PAS encore posé
        assertTrue(attente == true, "le jeu attend le choix de l'humain");
        assertTrue(jeu.getSerie(3).nombreDeCartes() == 1, "le 50 du bot attend son tour (le 5 passe avant)");

        // AGIR 2 : l'humain choisit la série 3 (la carte 30)
        boolean encore = jeu.choisirSerieHumain(2);

        // VÉRIFIER 2 : le tour est fini, tout est à sa place
        assertTrue(encore == false, "le tour est terminé après le choix");
        assertTrue(humain.getPile().nombreDeCartes() == 1, "l'humain a ramassé la série du 30");
        assertTrue(jeu.getSerie(2).derniereCarte().getValeur() == 5, "le 5 remplace la série ramassée");
        assertTrue(jeu.getSerie(3).nombreDeCartes() == 2, "le 50 du bot a été posé après le 40");
    }

    @Test
    void testEstMancheFinie() {
        // PRÉPARER
        Jeu jeu = creerJeuAvecSeries();
        Joueur humain = new Joueur("Humain", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);
        humain.getMain().ajouterCarte(new Carte(5));
        bot.getMain().ajouterCarte(new Carte(50));

        // 1. des cartes en main → pas finie
        assertTrue(jeu.estMancheFinie() == false, "la manche n'est pas finie tant qu'il reste des cartes");

        // 2. dernière carte trop petite → mains vides, mais choix en attente
        Carte carte = humain.getMain().prendreUneCarte(0);
        jeu.jouerTour(humain, carte);
        assertTrue(jeu.estMancheFinie() == false, "pas finie tant que l'humain n'a pas choisi sa série");

        // 3. après le choix → finie
        jeu.choisirSerieHumain(0);
        assertTrue(jeu.estMancheFinie() == true, "la manche est finie quand tout est joué");
    }

    @Test
    void testPositionDe() {
        // PRÉPARER : 3 joueurs dans le jeu, et un 4e qui n'y est PAS
        Jeu jeu = new Jeu();
        Joueur moi = new Joueur("Moi", false);
        Joueur bot1 = new Joueur("Bot 1", true, TypeBot.FACILE);
        Joueur bot2 = new Joueur("Bot 2", true, TypeBot.FACILE);
        jeu.ajouterJoueur(moi);
        jeu.ajouterJoueur(bot1);
        jeu.ajouterJoueur(bot2);

        Joueur inconnu = new Joueur("Inconnu", true, TypeBot.FACILE);   // créé, mais jamais ajouté

        // AGIR et VÉRIFIER : chaque joueur retrouve sa position
        assertTrue(jeu.positionDe(moi) == 0, "le premier joueur ajouté est en position 0");
        assertTrue(jeu.positionDe(bot1) == 1, "le deuxième joueur ajouté est en position 1");
        assertTrue(jeu.positionDe(bot2) == 2, "le troisième joueur ajouté est en position 2");

        // un joueur absent du jeu n'a pas de position
        assertTrue(jeu.positionDe(inconnu) == -1, "un joueur qui n'est pas dans le jeu renvoie -1");
    }

    @Test
    void testTourPasAPas() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur humain = new Joueur("Humain", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);
        bot.getMain().ajouterCarte(new Carte(35));

        // 1. préparer : rien n'est encore posé
        jeu.preparerTour(humain, new Carte(22));
        assertTrue(jeu.estTourEnCours(), "après la préparation, un tour est en cours");
        assertTrue(!jeu.attendChoixSerie(), "le 22 n'est pas trop petit : pas d'attente");
        assertTrue(jeu.getSerie(1).nombreDeCartes() == 1, "aucune carte n'est encore posée");

        // 2. première étape : le 22 (la plus petite) est posé
        assertTrue(jeu.poserProchaineCarte() == EtatTour.CARTE_POSEE, "1re étape : une carte est posée");
        assertTrue(jeu.getSerie(1).derniereCarte().getValeur() == 22, "le 22 est posé après le 20");
        assertTrue(jeu.getDerniereCartePosee().getValeur() == 22, "La carte 22 est la dernière carte posée");

        // 3. deuxième étape : le 35 du bot
        assertTrue(jeu.poserProchaineCarte() == EtatTour.CARTE_POSEE, "2e étape : une carte est posée");
        assertTrue(jeu.getDernierPoseur() == bot, "Bot est le dernier poseur");

        // 4. troisième étape : plus rien à poser
        assertTrue(jeu.poserProchaineCarte() == EtatTour.TOUR_FINI, "3e étape : le tour est fini");
        assertTrue(!jeu.estTourEnCours(), "après la fin, plus aucun tour en cours");
    }

    @Test
    void testDernierRamassage() {
        // PRÉPARER : séries 10, 20, 30, 40 ; l'humain joue 5 (trop petit), le bot a le 50
        Jeu jeu = creerJeuAvecSeries();
        Joueur humain = new Joueur("Humain", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);
        bot.getMain().ajouterCarte(new Carte(50));
        jeu.preparerTour(humain, new Carte(5));

        // AGIR 1 : l'humain ramasse la série du 30
        jeu.ramasserPourHumain(2);

        // VÉRIFIER 1
        assertTrue(jeu.getDernierRamasseur() == humain, "l'humain est le dernier à avoir ramassé");
        assertTrue(jeu.getDernierGain() == 3, "il a ramassé les têtes du 30");

        // AGIR 2 : le 50 du bot se pose sans ramasser
        jeu.poserProchaineCarte();

        // VÉRIFIER 2 : la nouvelle étape a effacé le ramassage précédent
        assertTrue(jeu.getDernierRamasseur() == null, "une étape sans ramassage efface le dernier ramasseur");
    }

    @Test
    void testGetClassement() {
        Jeu jeu = new Jeu();
        Joueur moi = new Joueur("Moi", false);
        Joueur bot1 = new Joueur("Bot 1", true, TypeBot.FACILE);
        Joueur bot2 = new Joueur("Bot 2", true, TypeBot.FACILE);
        jeu.ajouterJoueur(moi);
        jeu.ajouterJoueur(bot1);
        jeu.ajouterJoueur(bot2);

        moi.ajouterPoints(40);
        bot1.ajouterPoints(70);
        bot2.ajouterPoints(15);

        Joueur[] classement = jeu.getClassement();

        assertTrue(classement.length == 3, "le classement contient tous les joueurs");
        assertTrue(classement[0] == bot2, "le 1er est celui qui a le moins de têtes (Bot 2, 15)");
        assertTrue(classement[1] == moi, "le 2e est Moi (40)");
        assertTrue(classement[2] == bot1, "le dernier est celui qui a le plus de têtes (Bot 1, 70)");

        // VÉRIFIER : l'ordre de la partie n'a pas bougé
        assertTrue(jeu.getJoueur(0) == moi, "le classement ne modifie pas l'ordre des joueurs du jeu");
    }

    @Test
    void testDeuxHumains() {
        // PRÉPARER : séries 10, 20, 30, 40 ; deux humains et un bot
        Jeu jeu = creerJeuAvecSeries();
        Joueur alice = new Joueur("Alice", false);
        Joueur bob = new Joueur("Bob", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(alice);
        jeu.ajouterJoueur(bob);
        jeu.ajouterJoueur(bot);
        bot.getMain().ajouterCarte(new Carte(50));

        // 1. Alice choisit : il manque encore Bob
        jeu.choisirCarte(alice, new Carte(22));
        assertTrue(!jeu.tousLesHumainsOntChoisi(), "tant que Bob n'a pas choisi, on attend");

        // 2. Bob choisit une carte trop petite
        jeu.choisirCarte(bob, new Carte(5));
        assertTrue(jeu.tousLesHumainsOntChoisi(), "les deux humains ont choisi");

        // 3. on prépare et on joue : Bob (5) passe en premier, et doit choisir une série
        jeu.preparerTour();
        assertTrue(jeu.poserProchaineCarte() == EtatTour.ATTENTE_CHOIX, "le 5 de Bob est trop petit");
        assertTrue(jeu.getJoueurQuiDoitChoisir() == bob, "c'est Bob qui doit choisir, pas Alice");

        // 4. Bob ramasse, puis la suite se joue
        jeu.ramasserPourHumain(0);
        
        // pose les cartes restantes jusqu'à la fin du tour, puis vérifie :
        EtatTour etat;
        do {
            etat = jeu.poserProchaineCarte();
        } while (etat == EtatTour.CARTE_POSEE);

        assertTrue(jeu.getDernierTour().length == 3, "les 3 cartes font partie du tour");
        assertTrue(!jeu.tousLesHumainsOntChoisi(), "le tour suivant repart de zéro");
        assertTrue(!jeu.estTourEnCours(), "Le tour est terminé");
    }

    @Test
    void testAChoisi() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur alice = new Joueur("Alice", false);
        jeu.ajouterJoueur(alice);

        assertTrue(!jeu.aChoisi(alice), "au debut, Alice n'a pas choisi");
        jeu.choisirCarte(alice, new Carte(22));
        assertTrue(jeu.aChoisi(alice), "après choisirCarte, Alice a choisi");
    }

    @Test
    void testGetPoseur() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur humain = new Joueur("Humain", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);
        bot.getMain().ajouterCarte(new Carte(35));

        assertTrue(jeu.getPoseur(22) == -1, "avant tout tour, getPoseur renvoie -1");

        jeu.preparerTour(humain, new Carte(22));
        while (jeu.poserProchaineCarte() != EtatTour.TOUR_FINI) {}

        assertTrue(jeu.getPoseur(22) == 0, "Le 22 a été joué par l'humain");
        assertTrue(jeu.getPoseur(35) == 1, "le 35 a été posé par le bot");
        assertTrue(jeu.getPoseur(99) == -1, "le 99 n'a été posé par personne");
    }

    @Test
    void testGetMaMain() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        Joueur humain = new Joueur("Humain", false);
        jeu.ajouterJoueur(bot);   // le bot d'abord !
        jeu.ajouterJoueur(humain);

        assertTrue(jeu.getMaMain() == humain.getMain(), "getMaMain renvoie la main de l'humain, pas celle du bot");
        assertTrue(jeu.estMoi(0) == false, "Le joueur 0 n'est pas l'humain");
        assertTrue(jeu.estMoi(1) == true, "Le joueur 1 est humain");
        assertTrue(jeu.getTetesPile(1) == 0, "Le joueur 1 n'au aucune carte dans sa pile");
        assertTrue(jeu.getNom(0).equals("Bot"), "Le joueur 0 s'appelle Bot");
    }

    @Test
    void testGetMaMainSansHumain() {
        Jeu jeu = creerJeuAvecSeries();
        jeu.ajouterJoueur(new Joueur("Bot1", true, TypeBot.FACILE));
        jeu.ajouterJoueur(new Joueur("Bot2", true, TypeBot.FACILE));

        assertTrue(jeu.getMaMain() == null, "sans humain, getMaMain renvoie null");
    }

    @Test
    void testDevenirBot() {
        Joueur alice = new Joueur("alice", false);

        alice.devenirBot(TypeBot.DIFFICILE);

        assertTrue(alice.estAvatar(), "après devenirBot, alice est un bot");
        assertTrue(alice.getStrategie() != null, "le nouveau bot a une stratégie");
        assertTrue(alice.getTypeBot() == TypeBot.DIFFICILE, "le type du bot est celui demandé");
        assertTrue(alice.getNom().equals("alice (bot)"), "le nom indique de c'est un bot");
    }

    @Test 
    void testRedevenirHumain() {
        Joueur alice = new Joueur("alice", false);
        alice.getMain().ajouterCarte(new Carte(42));
        alice.ajouterPoints(12);

        alice.devenirBot(TypeBot.MOYEN);
        alice.redevenirHumain();
        assertFalse(alice.estAvatar(), "n'est plus un avatar");
        assertNull(alice.getStrategie(), "n'a plus de stratégie");
        assertEquals("alice", alice.getNom(), "a retouvé son nom exact, sans \" (bot)\"");
        assertEquals(42, alice.getMain().getCarte(0).getValeur(), "sa carte est toujours dans sa main");
        assertEquals(12, alice.getNombreDePoints(), "ses 12 points sont toujours là");
    }

    @Test 
    void testRedevenirHumainSansAvoirEteBot() {
        Joueur joueur = new Joueur("alice", false);

        joueur.redevenirHumain();

        assertEquals("alice", joueur.getNom(), "le nom d'un joueur qui n'a jamais été un bot reste intact");
        assertFalse(joueur.estAvatar(), "il est toujours humain");
    }

    @Test
    void testPreparerTourCarteDejaChoisie() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur alice = new Joueur("alice", false);
        jeu.ajouterJoueur(alice);
        alice.getMain().ajouterCarte(new Carte(42));
        alice.getMain().ajouterCarte(new Carte(55));
        alice.getMain().ajouterCarte(new Carte(66));

        Carte choisie = alice.getMain().prendreUneCarte(0);   // comme le serveur : le 42 quitte la main
        jeu.choisirCarte(alice, choisie);
        assertTrue(jeu.aChoisi(alice), "le 42 est bien mémorisé avant le départ");
        alice.devenirBot(TypeBot.MOYEN);

        jeu.preparerTour();

        assertTrue(jeu.getDernierTour()[0].getCarte().getValeur() == 42,
              "la carte choisie avant le départ (42) est bien jouée");
        assertTrue(alice.getMain().nombreDeCartes() == 2,
              "le bot n'a pas pris une 2e carte dans la main");
    }

    @Test
    void testGetClassementPositions() {
        Jeu jeu = new Jeu();
        Joueur moi = new Joueur("Moi", false);
        Joueur bot1 = new Joueur("Bot 1", true, TypeBot.FACILE);
        Joueur bot2 = new Joueur("Bot 2", true, TypeBot.FACILE);
        jeu.ajouterJoueur(moi);
        jeu.ajouterJoueur(bot1);
        jeu.ajouterJoueur(bot2);

        moi.ajouterPoints(40);
        bot1.ajouterPoints(70);
        bot2.ajouterPoints(15);

        int[] classement = jeu.getClassementPositions();

        assertTrue(classement.length == 3, "le classement contient tous les joueurs");
        assertTrue(classement[0] == 2, "le 1er est celui qui a le moins de têtes (Bot 2, 15)");
        assertTrue(classement[1] == 0, "le 2e est Moi (40)");
        assertTrue(classement[2] == 1, "le dernier est celui qui a le plus de têtes (Bot 1, 70)");

    }

    private int compterVues(Jeu jeu) {
        int nbVues = 0;
        for (int valeur = 1; valeur <= 104; valeur++) {
            if (jeu.estVue(valeur)) {
                nbVues++;
            }
        }
        return nbVues;
    }

    @Test
    void testMemoireDebutManche() {
        Jeu jeu = new Jeu();
        jeu.ajouterJoueur(new Joueur("Moi", false));
        jeu.ajouterJoueur(new Joueur("Bot 1", true, TypeBot.FACILE));
        jeu.ajouterJoueur(new Joueur("Bot 2", true, TypeBot.FACILE));

        jeu.preparerManche();

        int nbVues = compterVues(jeu);
        
        assertTrue(nbVues == 4, "au début d'une manche, seules les 4 cartes des séries sont vues");
        assertTrue(jeu.estVue(jeu.getSerie(0).derniereCarte().getValeur()), "la carte de la série 0 est vue");
    }

    @Test
    void testMemoireApresTour() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur humain = new Joueur("Moi", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);

        bot.getMain().ajouterCarte(new Carte(35));
        jeu.preparerTour(humain, new Carte(22));


        assertTrue(jeu.estVue(22) && jeu.estVue(35), "au début, seul le 22 et le 35 sont vues");
        assertTrue(!jeu.estVue(50), "La carte 50 n'est pas vue");
    }

    @Test
    void testMemoireNouvelleManche() {
        Jeu jeu = creerJeuAvecSeries();
        Joueur humain = new Joueur("Moi", false);
        Joueur bot = new Joueur("Bot", true, TypeBot.FACILE);
        jeu.ajouterJoueur(humain);
        jeu.ajouterJoueur(bot);

        jeu.preparerManche();

        assertTrue(compterVues(jeu) == 4, "au début de la manche, 4 cartes vues");

        jeu.preparerTour(humain, humain.getMain().prendreUneCarte(0));
        assertTrue(compterVues(jeu) > 4, "Le tour a bien mémorisé les cartes");

        jeu.preparerManche();
        assertTrue(compterVues(jeu) == 4, "La mémoire a bien été effacé");
    }

    @Test
    void testCartesInconnues() {
        Jeu jeu = new Jeu();
        Joueur moi = new Joueur("Moi", false);
        jeu.ajouterJoueur(moi);

        jeu.preparerManche();
        ArrayList<Integer> inconnues = jeu.cartesInconnues(moi);
        assertTrue(inconnues.size() == 90, "Pour un joueur, 90 cartes lui sont inconnues");

        boolean aucuneDeSesCartes = true;
        for (int i = 0; i < moi.getMain().nombreDeCartes(); i++) {
            int valeur = moi.getMain().getCarte(i).getValeur();
            if (inconnues.contains(valeur)) {
                aucuneDeSesCartes = false;
            }
        }
        assertTrue(aucuneDeSesCartes, "ses propres cartes ne sont pas inconnues pour lui");
    }

    @Test
    void testBotExpertEviteSixiemeCarte() {
        int nb45 = 0;

        for (int graine = 0; graine < 20; graine++) {
            Jeu jeu = creerJeuAvecSeries();
            jeu.getSerie(1).vider();
            for (int v = 16; v <= 20; v++) {
                jeu.getSerie(1).ajouterCarte(new Carte(v));
            }

            Joueur expert = new Joueur("Bot 1", true, TypeBot.EXPERT);
            jeu.ajouterJoueur(expert);

            // L'EXPERT simule toute la manche : ici, le 22 et le 45 coûtent presque pareil
            // (le 22 devra être joué de toute façon). Son choix dépend donc du hasard des
            // simulations : on vérifie une TENDANCE sur 20 graines fixes (mesuré : 17/20).
            expert.getMain().ajouterCarte(new Carte(22));
            expert.getMain().ajouterCarte(new Carte(45));
            jeu.ajouterJoueur(new Joueur("bot 2", true, TypeBot.MOYEN));

            Carte carteJouee = jeu.choisirCarteBot(expert);

            if (carteJouee.getValeur() == 45) {
                nb45++;
            }
        }
        assertTrue(nb45 >= 14, "l'EXPERT joue le 45 dans la grande majorité des cas (" + nb45 + " fois sur 20)");
    }

    @Test
    void testBotExpertCarteTropPetite() {
        Jeu jeu = creerJeuAvecSeries();
        jeu.ajouterJoueur(new Joueur("Bot 1", true, TypeBot.EXPERT));
        jeu.ajouterJoueur(new Joueur("Bot 2", true, TypeBot.MOYEN));

        int serie = jeu.choisirSerieBot(jeu.getJoueur(0));

        assertTrue(serie >= 0 && serie <= 3, "La serie est entre 0 et 3");
    }

    @Test
    void testBotExpertJoueLaCarteMenaceeEnPremier() {
        int nb18 = 0;
        for (int graine = 0; graine < 20; graine++) {
            Jeu jeu = creerJeuAvecSeries();
            Joueur expert = new Joueur("Expert", true, TypeBot.EXPERT);
            jeu.ajouterJoueur(expert);
            jeu.ajouterJoueur(new Joueur("Bot", true, TypeBot.MOYEN));

            expert.getMain().ajouterCarte(new Carte(18));
            expert.getMain().ajouterCarte(new Carte(41));

            StrategieBot bot = new BotExpert(new Random(graine));
            Carte carteJouee = bot.choisirCarte(expert, jeu);
            if (carteJouee.getValeur() == 18) {
                nb18++;
            }
        }
        assertTrue(nb18 >= 15, "l'EXPERT joue le 18 dans la grande majorité des cas (" + nb18 + " fois sur 20)");
    }

    @Test
    void testBotExpertAdversaireRealiste() {
        Jeu jeu = creerJeuAvecSeries();                 // séries 10, 20, 30, 40

        // CAS 1 : la carte la plus proche d'une série
        ArrayList<Integer> main1 = new ArrayList<>();
        main1.add(5);    // trop petite : évitée
        main1.add(35);   // écart 5 avec le 30
        main1.add(23);   // écart 3 avec le 20 : la plus proche
        main1.add(60);   // écart 20 avec le 40
        assertTrue(BotExpert.choisirCommeMoyen(jeu, main1, 0, main1.size()) == 23,
                "l'adversaire simulé joue la carte la plus proche d'une série");

        // CAS 2 : toutes les cartes sont trop petites
        ArrayList<Integer> main2 = new ArrayList<>();
        main2.add(7);
        main2.add(3);
        main2.add(9);
        assertTrue(BotExpert.choisirCommeMoyen(jeu, main2, 0, main2.size()) == 3,
                "si tout est dangereux, l'adversaire simulé joue sa plus petite carte");

        // CAS 3 : la carte la plus proche serait une 6e carte
        jeu.getSerie(1).vider();
        for (int v = 16; v <= 20; v++) {
            jeu.getSerie(1).ajouterCarte(new Carte(v));
        }
        ArrayList<Integer> main3 = new ArrayList<>();
        main3.add(21);   // écart 1… mais 6e carte : évitée
        main3.add(45);   // écart 5 avec le 40
        assertTrue(BotExpert.choisirCommeMoyen(jeu, main3, 0, main3.size()) == 45,
                "l'adversaire simulé évite la 6e carte, même si elle est la plus proche");

        // CAS 4 : le découpage des mains (« debut » et « taille »)
        ArrayList<Integer> deuxMains = new ArrayList<>();
        deuxMains.add(23); deuxMains.add(60);    // main de l'adversaire 0 : cases 0 et 1
        deuxMains.add(35); deuxMains.add(48);    // main de l'adversaire 1 : cases 2 et 3
        assertTrue(BotExpert.choisirCommeMoyen(jeu, deuxMains, 2, 2) == 35,
                "l'adversaire 1 ne choisit que dans SA main (cases 2 et 3), pas dans celle de l'adversaire 0");
    }

    @Test
    void testOptionsParDefaut() {
        OptionsPartie option = new OptionsPartie();

        assertTrue(option.getSeuil() == OptionsPartie.SEUIL_DEFAUT, "Le seuil par défaut est de 66");
        assertTrue(!option.estVarianteTactique(), "Il n'y a pas de variante tactique");
    }

    @Test
    void testOptionsSeuilInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new OptionsPartie(0, true), "un seuil de 0 est refusé");
    }

    @Test
    void testSeuilPersonnalise() {
        Jeu jeu = new Jeu(new OptionsPartie(30, false));
        Joueur j1 = new Joueur("Claude", false);
        jeu.ajouterJoueur(j1);

        j1.ajouterPoints(30);
        assertTrue(jeu.estFinie() == false, "à 30 points avec un seuil de 30, la partie continue");
        
        j1.ajouterPoints(1);     // attention : ajouterPoints AJOUTE, il ne remplace pas
        assertTrue(jeu.estFinie() == true, "à 31 points, la partie est finie");
    }

    private Jeu creerJeuVarianteTroisJoueurs() {
        Jeu jeu = new Jeu(new OptionsPartie(OptionsPartie.SEUIL_DEFAUT, true));
        jeu.ajouterJoueur(new Joueur("Bot 1", true, TypeBot.MOYEN));
        jeu.ajouterJoueur(new Joueur("Bot 2", true, TypeBot.MOYEN));
        jeu.ajouterJoueur(new Joueur("Bot 3", true, TypeBot.MOYEN));
        jeu.preparerManche();
        return jeu;
    }

    @Test
    void testVarianteTactiquePiocheVide() {
        Jeu jeu = creerJeuVarianteTroisJoueurs();

        assertTrue(jeu.getPioche().getNombreCartes() == 34, "au début nous avons 34 cartes");
        assertTrue(jeu.getPioche().nombreCartesDisponibles() == 0, "Après distribution, aucune cartes est diponibles");
    }

    @Test
    void testVarianteTactiquesCartesEnJeu() {
        Jeu jeu = creerJeuVarianteTroisJoueurs();

        boolean toutesDansLaVariante = true;

        for (int i = 0; i < 4; i++) {
            if (jeu.getSerie(i).derniereCarte().getValeur() > 34) {
                toutesDansLaVariante = false;
            }
        }

        for (int j = 0; j < jeu.getNombreJoueurs(); j++) {
            Main main = jeu.getJoueur(j).getMain();
            for (int c = 0; c < main.nombreDeCartes(); c++) {
                if (main.getCarte(c).getValeur() > 34) {
                    toutesDansLaVariante = false;
                }
            }
        }

        assertTrue(toutesDansLaVariante, "Toutes les cartes sont dans la variante");

    }

    @Test
    void testCartesInconnuesVariante() {
        Jeu jeu = creerJeuVarianteTroisJoueurs();

        ArrayList<Integer> inconnues = jeu.cartesInconnues(jeu.getJoueur(0));

        assertTrue(inconnues.size() == 20, "Nous avons 20 inconnues");
    }

    @Test
    void testDelaisParDefaut() {
        OptionsPartie options = new OptionsPartie(66, false);

        assertEquals(30, options.getDelaiCarte());
        assertEquals(15, options.getDelaiSerie());
    }

    @Test
    void testOptionsPartieAvecDelai() {
        OptionsPartie options = new OptionsPartie(66, false, 20, 10);

        assertEquals(20, options.getDelaiCarte());
        assertEquals(10, options.getDelaiSerie());
    }

    @Test
    void testDelaiCarteTropCourt() {
        assertThrows(IllegalArgumentException.class,
            () -> new OptionsPartie(66, false, 9, 15),
            "un délai de carte sous le minimum est refusé");
    }

    @Test
    void testDelaiCarteTropLong() {
        assertThrows(IllegalArgumentException.class,
            () -> new OptionsPartie(66, false, 61, 15),
            "un délai de carte au dessus du max est refusé");
    }   

    @Test
    void testDelaiSerieTropCourt() {
        assertThrows(IllegalArgumentException.class,
            () -> new OptionsPartie(66, false, 20, 4),
            "un délai de série sous le minimum  est refusé");
    }  

    @Test
    void testDelaiSerieTropLong() {
        assertThrows(IllegalArgumentException.class,
            () -> new OptionsPartie(66, false, 20, 31),
            "un délai de série au dessus du maximum est refusé");
    }  

    @Test
    void testDelaiCarteBornes() {
        OptionsPartie minimum = new OptionsPartie(66, false, 10, 15);
        OptionsPartie maximum = new OptionsPartie(66, false, 60, 15);

        assertEquals(10, minimum.getDelaiCarte(), "le minimum exact est accepté");
        assertEquals(60, maximum.getDelaiCarte(), "le maximum exact est accepté");
    }

    @Test
    void testDelaiSerieBornes() {
        OptionsPartie minimum = new OptionsPartie(66, false, 30, 5);
        OptionsPartie maximum = new OptionsPartie(66, false, 30, 30);

        assertEquals(5, minimum.getDelaiSerie(), "le minimum exact est accepté");
        assertEquals(30, maximum.getDelaiSerie(), "le maximum exact est accepté");
    }
 }