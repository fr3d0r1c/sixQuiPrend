package reseau;

public class FiltreChat {
    public static final int LONGUEUR_MAX = 100;

    private static final String[] MOTS_INTERDITS = { "putain", "connard", "batard", "idiot", "con" };

    public static String censurer(String texte) {
        String[] mots = texte.split(" ");
        String resultat = "";
        for (int i = 0; i < mots.length; i++) {
            String mot = mots[i];
            if (estInterdit(mot)) {
                mot = "*".repeat(mot.length());
            }
            if (i > 0) {
                resultat = resultat + " ";
            }
            resultat = resultat + mot;
        }
        return resultat;
    }

    private static boolean estInterdit(String mot) {
        String enMinuscules = mot.toLowerCase();
        for (String interdit : MOTS_INTERDITS) {
            if (enMinuscules.equals(interdit)) {
                return true;
            }
        }
        return false;
    }
}
