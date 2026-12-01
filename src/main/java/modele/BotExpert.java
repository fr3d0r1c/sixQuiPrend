package modele;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

public class BotExpert implements StrategieBot {

    private static final int NB_SIMULATIONS = 100;
    private final Random hasard;

    public BotExpert(Random hasard) {
        this.hasard = hasard;
    }

    public BotExpert() {
        this(new Random());
    }

    @Override
    public Carte choisirCarte(Joueur j, Jeu jeu) {
        Main main = j.getMain();
        ArrayList<Integer> inconnues = jeu.cartesInconnues(j);
        int nbAdversaires = jeu.getNombreJoueurs() - 1;

        int meilleurIndex = 0;
        double meilleureMoyenne = Double.MAX_VALUE;
        double meilleurRisque = Double.MAX_VALUE;
        int tailleMain = main.nombreDeCartes();

        for (int i = 0; i < main.nombreDeCartes(); i++) {
            int maCarte = main.getCarte(i).getValeur();

            ArrayList<Integer> resteDeMaMain = new ArrayList<>();
            for (int c = 0; c < main.nombreDeCartes(); c++) {
            if (c != i) {
                resteDeMaMain.add(main.getCarte(c).getValeur());
            }
        }

            int total = 0;
            for (int s = 0; s < NB_SIMULATIONS; s++) {
                total = total + simulerFinDeManche(jeu, maCarte, resteDeMaMain, inconnues, nbAdversaires, tailleMain);
            }

            double moyenne = (double) total / NB_SIMULATIONS;
            double risqueCarte = risque(jeu, main.getCarte(i));

            boolean meilleure = moyenne < meilleureMoyenne;
            boolean egaliteMaisPlusSure = moyenne == meilleureMoyenne && risqueCarte < meilleurRisque;
            if (meilleure || egaliteMaisPlusSure) {
                meilleureMoyenne = moyenne;
                meilleurRisque = risqueCarte;
                meilleurIndex = i;
            }
        }

        return main.prendreUneCarte(meilleurIndex);
    }

    public static int choisirCommeMoyen(Jeu jeu, ArrayList<Integer> cartes, int debut, int taille) {
        return new EtatSimule(jeu).choisirCommeMoyen(cartes, debut, taille);
    }

    private double risque(Jeu jeu, Carte carte) {
        int numeroSerie = jeu.trouverSerie(carte);
        if (numeroSerie == -1) {
            return Double.MAX_VALUE;
        }
        Serie serie = jeu.getSerie(numeroSerie);
        if (serie.nombreDeCartes() == 5) {
            return Double.MAX_VALUE;
        }
        int ecart = carte.getValeur() - serie.derniereCarte().getValeur();
        int placesRestantes = 5 - serie.nombreDeCartes();
        return (double) ecart / placesRestantes;
    }

    private int simulerFinDeManche(Jeu jeu, int maCarte, ArrayList<Integer> resteDeMaMain,
                                    ArrayList<Integer> inconnues, int nbAdversaires, int tailleMain) {
        Collections.shuffle(inconnues, hasard);
        EtatSimule etat = new EtatSimule(jeu);

        // 1. les mains : des COPIES, pour ne jamais toucher aux vraies listes
        ArrayList<ArrayList<Integer>> mainsAdverses = new ArrayList<>();
        ArrayList<Integer> maMain = new ArrayList<>(resteDeMaMain);
        for (int a = 0; a < nbAdversaires; a++) {
            int debut = a * tailleMain;
            mainsAdverses.add(new ArrayList<>(inconnues.subList(debut, debut + tailleMain)));
        }

        // 2. les tours, jusqu'à ce que les mains soient vides
        int cout = 0;
        for (int tour = 0; tour < tailleMain; tour++) {
            // ma carte : celle qu'on teste au 1er tour, puis « comme MOYEN »
            int carteMoi;
            if (tour == 0) {
                carteMoi = maCarte;
            } else {
                carteMoi = etat.choisirCommeMoyen(maMain, 0, maMain.size());
                maMain.remove(Integer.valueOf(carteMoi));
            }

            // les cartes du tour : la mienne + celle de chaque adversaire
            int[] cartes = new int[nbAdversaires + 1];
            cartes[0] = carteMoi;
            for (int a = 0; a < nbAdversaires; a++) {
                ArrayList<Integer> saMain = mainsAdverses.get(a);
                int sa = etat.choisirCommeMoyen(saMain, 0, saMain.size());
                saMain.remove(Integer.valueOf(sa));
                cartes[a + 1] = sa;
            }
            Arrays.sort(cartes);

            // on pose, et on compte ce que JE ramasse
            for (int k = 0; k < cartes.length; k++) {
                int ramasse = etat.poser(cartes[k]);
                if (cartes[k] == carteMoi) {
                    cout = cout + ramasse;
                }
            }
        }
        return cout;
    }

    @Override
    public int choisirSerie(Joueur j, Jeu jeu) {
        return jeu.trouverSerieMoinsChere();                           // comme MOYEN et DIFFICILE
    }
}
