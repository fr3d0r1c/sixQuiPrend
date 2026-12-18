package reseau;

import java.security.SecureRandom;
public class GenerateurCode {
    
    public static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    public static final int LONGUEUR = 6;

    private static final SecureRandom HASARD = new SecureRandom();
    public static String generer() {
        StringBuilder code = new StringBuilder(ALPHABET.length());
        for (int i = 0; i < LONGUEUR; i++) {
            int indice = HASARD.nextInt(ALPHABET.length());
            code.append(ALPHABET.charAt(indice));
        }
        return code.toString();
    }

     public static String normaliser(String saisie) {
        return saisie.trim().toUpperCase();
    }
}
