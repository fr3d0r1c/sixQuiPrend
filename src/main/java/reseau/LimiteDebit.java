package reseau;

import java.util.function.LongSupplier;

public class LimiteDebit {
    private final int capacite;
    private final double jetonsParSeconde;
    private final LongSupplier horloge;      // donne l'heure en millisecondes
    private double jetons;
    private long dernierRemplissage;

    public LimiteDebit(int capacite, double jetonsParSeconde, LongSupplier horloge) {
        this.capacite = capacite;
        this.jetonsParSeconde = jetonsParSeconde;
        this.horloge = horloge;
        this.jetons = capacite;                 // le seau commence plein
        this.dernierRemplissage = horloge.getAsLong();
    }

    public LimiteDebit(int capacite, double jetonsParSeconde) {
        this(capacite, jetonsParSeconde, System::currentTimeMillis);   // la vraie horloge, pour le serveur
    }

    public boolean autoriser() {
        remplir();
        if (jetons >= 1) {
            jetons--;
            return true;
        }
        return false;
    }

    private void remplir() {
        long maintenant = horloge.getAsLong();
        double secondesEcoulees = (maintenant - dernierRemplissage) / 1000.0;
        jetons = Math.min(capacite, jetons + secondesEcoulees * jetonsParSeconde);   // jamais plus que la capacité
        dernierRemplissage = maintenant;
    }
}
