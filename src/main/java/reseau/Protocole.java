package reseau;

import modele.Jeu;
import modele.Main;
import modele.Serie;
import modele.Joueur;
import modele.TypeBot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class Protocole {
    public static final int LONGUEUR_MAX_LIGNE = 1024;
    
    public static String commande(String ligne) {
        int espace = ligne.indexOf(' ');
        if (espace == -1) {
            return ligne;
        }
        return ligne.substring(0, espace);
    }

    public static String donnees(String ligne) {
        int espace = ligne.indexOf(' ');
        if (espace == -1) {
            return "";
        }
        return ligne.substring(espace + 1);
    }

    public static String encoderMain(Main main) {
        String texte = "MAIN";
        for (int i = 0; i < main.nombreDeCartes(); i++) {
            texte = texte + " " + main.getCarte(i).getValeur();
        }
        return texte;
    }
    
    public static int[] decoderValeurs(String donnees) {
        if (donnees.isEmpty()) {
            return new int[0];                     // une main vide : un tableau de 0 case
        }
        String[] morceaux = donnees.split(" ");    // découpe le texte à chaque espace
        int[] valeurs = new int[morceaux.length];
        for (int i = 0; i < morceaux.length; i++) {
            valeurs[i] = Integer.parseInt(morceaux[i]);    // "27" (texte) → 27 (nombre)
        }
        return valeurs;
    }

    public static String encoderSeries(Jeu jeu) {
        String texte = "SERIES ";
        for (int i = 0; i < 4; i++) {
            if (i > 0) {
                texte = texte + "|";
            }
            Serie serie = jeu.getSerie(i);
            for (int k = 0; k < serie.nombreDeCartes(); k++) {
                if (k > 0) {
                    texte = texte + ",";
                }
                texte = texte + serie.getCarte(k).getValeur();
            }
        }
        return texte;
    }

    public static int[][] decoderSeries(String donnees) {
        if (donnees.isEmpty()) {
            return new int[0][];
        }
        String[] morceauxSeries = donnees.split("\\|");
        int[][] series = new int[morceauxSeries.length][];
        for (int i = 0; i < morceauxSeries.length; i++) {
            String[] morceauxCartes = morceauxSeries[i].split(",");
            series[i] = new int[morceauxCartes.length];
            for (int k = 0; k < morceauxCartes.length; k++) {
                series[i][k] = Integer.parseInt(morceauxCartes[k]);
            }
        }
        return series;
    }

    public static String encoderScores(Jeu jeu) {
        String texte = "SCORES ";
        for (int i = 0; i < jeu.getNombreJoueurs(); i++) {
            if (i > 0) {
                texte = texte + "|";
            }
            Joueur joueur = jeu.getJoueur(i);
            int nbPoints = joueur.getNombreDePoints();
            int nbPile = joueur.getPile().calculPoints();

            texte = texte + nbPoints + "," + nbPile;
        }

        return texte;
    }

    public static int[][] decoderScores(String donnees) {
        return decoderSeries(donnees);
    }

    public static String encoderJoueurs(Jeu jeu) {
        String texte = "JOUEURS ";
        for (int i = 0; i < jeu.getNombreJoueurs(); i++) {
            if (i > 0) {
                texte = texte + ";";
            }
            Joueur joueur = jeu.getJoueur(i);

            texte = texte + joueur.getNom();
        }

        return texte;
    }

    public static String[] decoderJoueurs(String donnees) {
        if (donnees.isEmpty()) {
            return new String[0];
        }
        return donnees.split(";");
    }

    public static String encoderClassement(Jeu jeu) {
        Joueur[] classement = jeu.getClassement();
        String texte = "FIN_PARTIE ";
        for (int i = 0; i < classement.length; i++) {
            if (i > 0) {
                texte = texte + ";";
            }
            texte = texte + jeu.positionDe(classement[i]);      // sa POSITION, pas son nom
        }
        return texte;
    }

    public static int[] decoderClassement(String donnees) {
        if (donnees.isEmpty()) {
            return new int[0];
        }
        String[] morceaux = donnees.split(";");
        int[] positions = new int[morceaux.length];
        for (int i = 0; i < morceaux.length; i++) {
            positions[i] = Integer.parseInt(morceaux[i]);
        }
        return positions;
    }

    public static List<InfoSalon> decoderSalons(String donnees) {
        List<InfoSalon> liste = new ArrayList<>();
        if (donnees.isEmpty()) {
            return liste;
        }

        // Chaque salon est séparé par ';' et ses champs par ','.
        for (String morceau : donnees.split(";")) {
            String[] champs = morceau.split(",");
            String[] places = champs[1].split("/");
            liste.add(new InfoSalon(
                    Integer.parseInt(champs[0]),
                    Integer.parseInt(places[0]),
                    Integer.parseInt(places[1]),
                    Integer.parseInt(champs[2]),
                    TypeBot.valueOf(champs[3]),
                    Integer.parseInt(champs[4]),
                    champs[5].equals("oui"),
                    champs.length > 6 && champs[6].equals("oui")
                ));
            }
        return liste;
    }

    public static Map<String, String> decoderOptions(String donnees, Set<String> clesAutorisees) {
        Map<String, String> options = new HashMap<>();
        if (donnees.isBlank()) {
            return options;
        }
        for (String morceau : donnees.trim().split(" +")) {
            int egal = morceau.indexOf('=');
            if (egal == -1 || egal == 0) {
                throw new IllegalArgumentException("absence de = ou clé vide : " + morceau);
            }
            String cle = morceau.substring(0, egal).toLowerCase();
            String valeur = morceau.substring(egal + 1);
            if (!clesAutorisees.contains(cle)) {
                throw new IllegalArgumentException("clé non autorisée : " + cle);
            }
            if (valeur.isEmpty()) {
                throw new IllegalArgumentException("valeur vide pour la clé : " + cle);
            }
            if (options.containsKey(cle)) {
                throw new IllegalArgumentException("Existe déja " + cle);
            }
            options.put(cle, valeur);
        }
        return options;
    }
}