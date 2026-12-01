package modele;

import java.util.ArrayList;

public class EtatSimule {
    private final int[] derniere = new int[4];
    private final int[] nbCartes = new int[4];
    private final int[] tetes = new int[4];

    public EtatSimule(Jeu jeu) {
        for (int i = 0; i < 4; i++) {
            Serie serie = jeu.getSerie(i);
            derniere[i] = serie.derniereCarte().getValeur();
            nbCartes[i] = serie.nombreDeCartes();
            tetes[i] = serie.calculPoints();
        }
    }

    public int poser(int v) {
        int tetesCarte = new Carte(v).getNombreTetesDeBoeuf();
        int s = serieCible(v);
        int ramasse = 0;
        if (s == -1 || nbCartes[s] == 5) {
            if (s == -1) {
                s = serieMoinsChere();
            }
            ramasse = tetes[s];
            derniere[s] = v;
            nbCartes[s] = 1;
            tetes[s] = tetesCarte;
        } else {
            derniere[s] = v;
            nbCartes[s]++;
            tetes[s] = tetes[s] + tetesCarte;
        }
        return ramasse;
    }

    public int choisirCommeMoyen(ArrayList<Integer> cartes, int debut, int taille) {
        // ... comme BotExpert.choisirCommeMoyen, mais avec serieCible(v) et nbCartes[s]
        //     au lieu de jeu.trouverSerie et jeu.getSerie ...
        int meilleureCarte = -1;
        int meilleurEcart = Integer.MAX_VALUE;
        int plusPetite = Integer.MAX_VALUE;

        for (int k = debut; k < debut + taille; k++) {
            int v = cartes.get(k);
            
            if (v < plusPetite) {
                plusPetite = v;
            }

            int numeroSerie = serieCible(v);
            if (numeroSerie == -1) {
                continue;
            }
            if (nbCartes[numeroSerie] == 5) {
                continue;
            }
            int ecart = v - derniere[numeroSerie];
            if (ecart < meilleurEcart) {
                meilleurEcart = ecart;
                meilleureCarte = v;
            }
        }

        if (meilleureCarte == -1) {
            meilleureCarte = plusPetite;
        }
        return meilleureCarte;
    }

    private int serieCible(int v) { 
        int meilleureSerie = -1;
		int meilleureValeur = -1;

        for (int i = 0; i < 4; i++) {
            int valeurSerie = this.derniere[i];

            if (valeurSerie < v) {
                if (valeurSerie > meilleureValeur) {
                    meilleureValeur = valeurSerie;
                    meilleureSerie = i;
                }
            }
        }

        return meilleureSerie;
    }

    private int serieMoinsChere() { 
        int meilleureSerie = 0;
        int ptsSerie = Integer.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            int nbTetes = tetes[i];
            if (nbTetes < ptsSerie) {
                ptsSerie = nbTetes;
                meilleureSerie = i;
            }
        }

        return meilleureSerie;
    }
}
