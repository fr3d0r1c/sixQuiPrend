package modele;

import java.time.LocalDate;

public class ResultatPartie {
    private final LocalDate date;
    private final TypeBot niveau;
    private final int nbBots;
    private final int score;
    private final boolean victoire;

    public ResultatPartie(LocalDate date, TypeBot niveau, int nbBots, int score, boolean victoire) {
        this.date = date;
        this.niveau = niveau;
        this.nbBots = nbBots;
        this.score = score;
        this.victoire = victoire;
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

    public String versLigne() {
        return date + ";" + niveau + ";" + nbBots + ";" + score + ";" + (victoire ? "oui" : "non");
    }

    public static ResultatPartie depuisLigne(String ligne) {
        String[] morceaux = ligne.split(";");
        if (morceaux.length != 5) {
            throw new IllegalArgumentException("Nombre de champs incorrect : " + ligne);
        }
        LocalDate date = LocalDate.parse(morceaux[0]);
        TypeBot niveau = TypeBot.valueOf(morceaux[1]);
        int nbBots = Integer.parseInt(morceaux[2]);
        int score = Integer.parseInt(morceaux[3]);
        boolean victoire;
        if (morceaux[4].equals("oui")) {
            victoire = true;
        } else if (morceaux[4].equals("non")) {
            victoire = false;
        } else {
            throw new IllegalArgumentException("Champ incorrect : " + morceaux[4]);
        }
        return new ResultatPartie(date, niveau, nbBots, score, victoire);
    }
}
