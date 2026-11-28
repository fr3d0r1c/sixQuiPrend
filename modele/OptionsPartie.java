package modele;

public class OptionsPartie {
    public static final int SEUIL_DEFAUT = 66;

    private int seuil;
    private boolean varianteTactique;

    public OptionsPartie() {
        this(SEUIL_DEFAUT, false);
    }

    public OptionsPartie(int seuil, boolean varianteTactique) {
        if (seuil <= 0) {
            throw new IllegalArgumentException("Le seuil doit etre une valeur positif");
        }
        this.seuil = seuil;
        this.varianteTactique = varianteTactique;
    }

    public int getSeuil() { return this.seuil; }
    public boolean estVarianteTactique() { return this.varianteTactique; }
}
