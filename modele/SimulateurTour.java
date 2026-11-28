package modele;

import java.util.Arrays;

public class SimulateurTour {
    
    public static int coutPour(Jeu jeu, int maCarte, int[] cartesAdverses) {
        EtatSimule etat = new EtatSimule(jeu);

        // 2. toutes les cartes du tour, triées (comme ordonnerCartesJouees)
        int[] cartes = new int[cartesAdverses.length + 1];
        cartes[0] = maCarte;
        for (int i = 0; i < cartesAdverses.length; i++) {
            cartes[i + 1] = cartesAdverses[i];
        }
        Arrays.sort(cartes);

        // 3. on pose chaque carte, dans l'ordre, avec les règles du jeu
        int cout = 0;
        for (int k = 0; k < cartes.length; k++) {
            int ramasse = etat.poser(cartes[k]);
            if (cartes[k] == maCarte) {
                cout = cout + ramasse;
            }
        }
        return cout;
    }

}
