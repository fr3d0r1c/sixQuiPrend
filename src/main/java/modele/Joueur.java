package modele;

public class Joueur {
    private String nom;
    private Pile maPile;
    private Main maMain;
    private int nombreDePoints;
    private boolean avatar;
    private TypeBot typeBot;
    private StrategieBot strategie;
    private static final String SUFFIXE_BOT = " (bot)";

    public Joueur(String nom, boolean estUnAvatar, TypeBot typeBot) {
        this.nom = nom;
        this.avatar = estUnAvatar;
        if (estUnAvatar) {
            this.typeBot = typeBot;
            this.strategie = typeBot.creerStrategie();
        }
        this.nombreDePoints = 0;
        this.maPile = new Pile();
        this.maMain = new Main();
    }

    public Joueur(String nom, boolean estUnAvatar) {
        this(nom, estUnAvatar, TypeBot.ALEATOIRE);
    }

    public String getNom() {
        return this.nom;
    }

    public TypeBot getTypeBot() {
        return this.typeBot;
    }

    public StrategieBot getStrategie() {
        return this.strategie;
    }

    public int getNombreDePoints() {
        return this.nombreDePoints;
    }

    public Pile getPile() {
        return this.maPile;
    }

    public Main getMain() {
        return this.maMain;
    }

    public boolean estAvatar() {
        return this.avatar;
    }

    public void ajouterPoints(int nbPoints) {
        this.nombreDePoints = this.nombreDePoints + nbPoints;
    }

    public void devenirBot(TypeBot type) {
        this.avatar = true;
        this.typeBot = type;
        this.strategie = type.creerStrategie();
        this.nom = this.nom + SUFFIXE_BOT;
    }

    public void redevenirHumain() {
        this.avatar = false;
        this.typeBot = null;
        this.strategie = null;
        if (this.nom.endsWith(SUFFIXE_BOT)) {
            int calcul = this.nom.length() - SUFFIXE_BOT.length();
            this.nom = this.nom.substring(0, calcul);
        }
    }
}
