package modele;

import java.time.LocalDate;

public class ResultatPartie {
    private final LocalDate date;
    private final TypeBot niveau;
    private final int nbBots;
    private final int score;
    private final boolean victoire;
    private final int seuil;
    private final boolean variante;

    public ResultatPartie(LocalDate date, TypeBot niveau, int nbBots, int score, boolean victoire, int seuil, boolean variante) {
        this.date = date;
        this.niveau = niveau;
        this.nbBots = nbBots;
        this.score = score;
        this.victoire = victoire;
        this.seuil = seuil;
        this.variante = variante;
    }

    public ResultatPartie(LocalDate date, TypeBot niveau, int nbBots, int score, boolean victoire) {
        this(date, niveau, nbBots, score, victoire, OptionsPartie.SEUIL_DEFAUT, false);
    }

    public LocalDate getDate() {
        return this.date;
    }

    public TypeBot getNiveau() {
        return this.niveau;
    }

    public int getNbBots() {
        return this.nbBots;
    }

    public int getScore() {
        return this.score;
    }

    public boolean estVictoire() {
        return this.victoire;
    }

    public int getSeuil() {
        return this.seuil;
    }

    public boolean estVariante() {
        return this.variante;
    }

    public String versLigne() {
        return date + ";" + niveau + ";" + nbBots + ";" + score + ";" + (victoire ? "oui" : "non") + ";" + seuil + ";" + (variante ? "oui" : "non");
    }

    private static boolean lireOuiNon(String texte) {
        if (texte.equals("oui")) {
            return true;
        }
        if (texte.equals("non")) {
            return false;
        }
        throw new IllegalArgumentException("oui ou non attendu : " + texte);
    }

    public static ResultatPartie depuisLigne(String ligne) {
        String[] morceaux = ligne.split(";");
        if (morceaux.length != 5 && morceaux.length != 7) {
            throw new IllegalArgumentException("Nombre de champs incorrect : " + ligne);
        }
        LocalDate date = LocalDate.parse(morceaux[0]);
        TypeBot niveau = TypeBot.valueOf(morceaux[1]);
        int nbBots = Integer.parseInt(morceaux[2]);
        int score = Integer.parseInt(morceaux[3]);
        boolean victoire = lireOuiNon(morceaux[4]);
        if (morceaux.length == 5) {
            return new ResultatPartie(date, niveau, nbBots, score, victoire);
        }

        int seuil = Integer.parseInt(morceaux[5]);
        boolean variante = lireOuiNon(morceaux[6]);
        return new ResultatPartie(date, niveau, nbBots, score, victoire, seuil, variante);
    }
}
