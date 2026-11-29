package modele;

import java.util.ArrayList;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Statistiques {
    private final ArrayList<ResultatPartie> resultats = new ArrayList<>();

    public void ajouter(ResultatPartie resultat) { resultats.add(resultat); }

    // vrai si cette partie doit être comptée pour ce niveau (null = tous)
    private boolean concerne(ResultatPartie r, TypeBot niveau) {
        return niveau == null || r.getNiveau() == niveau;
    }

    public int nbParties(TypeBot niveau) {
        int nb = 0;
        for (ResultatPartie r : resultats) {
            if (concerne(r, niveau)) {
                nb++;
            }
        }
        return nb;
    }

    public int nbVictoires(TypeBot niveau) { 
        int nb = 0;
        for (ResultatPartie r : resultats) {
            if (concerne(r, niveau) && r.estVictoire()) {
                nb++;
            }
        }
        return nb;
     }

    // le plus petit score (le meilleur), ou -1 si aucune partie ne correspond
    public int meilleurScore(TypeBot niveau) {
        int meilleur = Integer.MAX_VALUE;
        for (ResultatPartie r : resultats) {
            if (concerne(r, niveau) && r.getScore() < meilleur) {
                meilleur = r.getScore();
            }
        }
        if (meilleur == Integer.MAX_VALUE) { 
            return -1;
        }
        return meilleur;
    }

    public double scoreMoyen(TypeBot niveau) {
        int total = 0;
        int nb = 0;
        for (ResultatPartie r : resultats) {
            if (concerne(r, niveau)) {
                total += r.getScore();
                nb++;
            }
        }
        if (nb == 0) {
            return -1;
        }
        return (double) total / nb;
    }

    public static Statistiques charger(Path fichier) {
        Statistiques stats = new Statistiques();
        if (!Files.exists(fichier)) {
            return stats;
        }
        try {
            for (String ligne : Files.readAllLines(fichier)) {
                if (ligne.isBlank()) {
                    continue;
                }
                try {
                    stats.ajouter(ResultatPartie.depuisLigne(ligne));
                } catch (RuntimeException e) {
                    System.out.println("Ligne ignorée : " + ligne);
                }
            }
        } catch (IOException e) {
            System.out.println("Impossible de lire " + fichier + " : " + e.getMessage());
        }
        return stats;
    }

    public void enregistrer(ResultatPartie resultat, Path fichier) {
        ajouter(resultat);
        try {
            Files.writeString(fichier, resultat.versLigne() + System.lineSeparator(), 
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Impossible d'enregistrer la partie : " + e.getMessage());
        }
    }

    public Statistiques pourRegles(int seuil, boolean variante) {
        Statistiques filtrees = new Statistiques();
        for (ResultatPartie r : resultats) {
            if (r.getSeuil() == seuil && r.estVariante() == variante) {
                filtrees.ajouter(r);
            }
        }
        return filtrees;
    }

}
