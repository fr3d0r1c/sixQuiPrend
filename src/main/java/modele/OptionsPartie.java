package modele;

public class OptionsPartie {
    public static final int DELAI_CARTE_MIN = 10, DELAI_CARTE_DEFAUT = 30, DELAI_CARTE_MAX = 60;
    public static final int DELAI_SERIE_MIN = 5, DELAI_SERIE_DEFAUT = 15, DELAI_SERIE_MAX = 30;
    
    public static final int SEUIL_DEFAUT = 66;
    public static final int SEUIL_MIN = 10;
    public static final int SEUIL_MAX = 200;

    private int seuil;
    private boolean varianteTactique;
    private int delaiCarte;
    private int delaiSerie;

    public OptionsPartie() {
        this(SEUIL_DEFAUT, false);
    }

    public OptionsPartie(int seuil, boolean varianteTactique) {
        this(seuil, varianteTactique, DELAI_CARTE_DEFAUT, DELAI_SERIE_DEFAUT);
    }

    public OptionsPartie(int seuil, boolean variante, int delaiCarte, int delaiSerie) {
        if (seuil < SEUIL_MIN || seuil > SEUIL_MAX) {
            throw new IllegalArgumentException("Le seuil doit être entre " + SEUIL_MIN + " et " + SEUIL_MAX);
        }
        if (delaiCarte < DELAI_CARTE_MIN || delaiCarte > DELAI_CARTE_MAX) {
            throw new IllegalArgumentException("Le délai pour choisir la carte doit être entre " + DELAI_CARTE_MIN + " et " + DELAI_CARTE_MAX);
        }
        if (delaiSerie < DELAI_SERIE_MIN || delaiSerie > DELAI_SERIE_MAX) {
            throw new IllegalArgumentException("Le délai pour choisir la série doit être entre " + DELAI_SERIE_MIN + " et " + DELAI_SERIE_MAX);
        }

        this.seuil = seuil;
        this.varianteTactique = variante;
        this.delaiCarte = delaiCarte;
        this.delaiSerie = delaiSerie;
    }

    public int getSeuil() { return this.seuil; }
    public int getDelaiCarte() { return this.delaiCarte; }
    public int getDelaiSerie() { return this.delaiSerie; }
    public boolean estVarianteTactique() { return this.varianteTactique; }
}
