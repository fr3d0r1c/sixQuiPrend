package modele;

public class OptionsPartie {
    public static final int SEUIL_DEFAUT = 66;
    public static final int SEUIL_MIN = 10;
    public static final int SEUIL_MAX = 200;

    private int seuil;
    private boolean varianteTactique;

    public OptionsPartie() {
        this(SEUIL_DEFAUT, false);
    }

    public OptionsPartie(int seuil, boolean varianteTactique) {
        if (seuil < SEUIL_MIN || seuil > SEUIL_MAX) {
            throw new IllegalArgumentException("Le seuil doit être entre " + SEUIL_MIN + " et " + SEUIL_MAX);
        }
        this.seuil = seuil;
        this.varianteTactique = varianteTactique;
    }

    public int getSeuil() { return this.seuil; }
    public boolean estVarianteTactique() { return this.varianteTactique; }
}
