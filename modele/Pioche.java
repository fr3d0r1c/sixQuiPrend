package modele;
import java.util.Random;

public class Pioche {
    public static final int NB_CARTES_MAX = 104;

    private Carte[] liste;
    private int nombreCartesPiochees;

    public Pioche() {
        this(NB_CARTES_MAX);
    }

    public Pioche(int nbCartes) {
        this.liste = new Carte[nbCartes];
        this.nombreCartesPiochees = 0;
        for (int i = 0; i < getNombreCartes(); i++){
            liste[i] = new Carte(i + 1);
        }

        melanger();
    }

    private void melanger() {
        Random r = new Random();

        for (int k = 0; k < 1000; k++) {
            int i = r.nextInt(getNombreCartes());
            int j = r.nextInt(getNombreCartes());

            Carte temp = liste[i];
            liste[i] = liste[j];
            liste[j] = temp;
        }
    }

    public int getNombreCartes() { return liste.length; }

    public int nombreCartesDisponibles() {
        int nombreCarteDisponible = getNombreCartes() - this.nombreCartesPiochees;
        return nombreCarteDisponible;
    }

    public Carte getCarte(int numero) {
        return this.liste[numero];
    }

    public boolean estDisponible(int numero) {
        if (numero < 0 || numero >= getNombreCartes()) {
            return false;
        }
        return numero >= nombreCartesPiochees;
    }

    public void reinitialiser() {
        melanger();
        this.nombreCartesPiochees = 0;
    }

    public Carte piocher() {
        if (nombreCartesPiochees == getNombreCartes()) {
            return null;
        } 
        
        Carte carte = liste[nombreCartesPiochees];
        nombreCartesPiochees++;

        return carte;
    }

    @Override
    public String toString() {
        return "Pioche : " + 
        nombreCartesDisponibles()
        + " cartes disponibles sur " + getNombreCartes();
    }
}
