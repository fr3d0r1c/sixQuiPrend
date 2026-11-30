package modele;

import java.util.ArrayList;

public class Historique {
    public static final int TAILLE_MAX = 50;

    private final ArrayList<String> lignes = new ArrayList<>();

    public void ajouterPose(String nom, int valeur) {
        ajouter(nom + " pose " + valeur);
    }

    public void ajouterRamassage(String nom, int tetes) {
        ajouter(nom + " ramasse " + tetes + " 🐮");
    }

    public void ajouterNouvelleManche(int numero) {
        ajouter("--- Manche " + numero + " ---");
    }

    public void ajouterNouveauTour(int numero) {
        ajouter("· Tour " + numero + " ·");
    }

    private void ajouter(String ligne) {
        lignes.add(ligne);
        if (lignes.size() > TAILLE_MAX) {
            lignes.remove(0); // on oublie la ligne la plus ancienne
        }
    }

    public int taille() { return lignes.size(); }
    public String getLigne(int i) { return lignes.get(i); }

    public void vider() { lignes.clear(); }

    public void ajouterMessage(String nom, String texte) {
        ajouter("💬 " + nom + " : " + texte);
    }
}
