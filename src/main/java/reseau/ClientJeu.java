package reseau;

import modele.Joueur;

public class ClientJeu {
    private final Canal canal;
    private final ServeurJeu serveur;
    private Joueur joueur;
    private String pseudo;
    private Salon salon;

    private static final int RAFALE_MESSAGES = 10;
    private static final double MESSAGES_PAR_SECONDE = 5;
    private static final int AVERTISSEMENTS_MAX = 10;
    private static final double AVERTISSEMENTS_PAR_SECONDE = 1;

    private final LimiteDebit debit = new LimiteDebit(RAFALE_MESSAGES, MESSAGES_PAR_SECONDE);
    private final LimiteDebit patience = new LimiteDebit(AVERTISSEMENTS_MAX, AVERTISSEMENTS_PAR_SECONDE);

    public static final int ECHECS_CODE_MAX = 10;
    private int echecsCode = 0;
    private boolean expulse = false;

    public ClientJeu(Canal canal, ServeurJeu serveur) {
        this.canal = canal;
        this.serveur = serveur;
    }

    public void envoyer(String message) {
        canal.envoyer(message);
    }

    public boolean recevoir(String ligne) {
        if (!debit.autoriser()) {
            if (!patience.autoriser()) {
                expulser("trop de messages");
                return false;
            }
            envoyer("ERREUR Trop de messages, ralentis");
            return true;
        }
        try {
            serveur.recevoir(this, ligne);
        } catch (RuntimeException e) {
            // un bug du serveur : on le journalise, on prévient le client, et on CONTINUE
            System.out.println("Erreur en traitant « " + ligne + " » :");
            e.printStackTrace();
            envoyer("ERREUR Problème au niveau du serveur");
        }
        return !expulse;
    }

    public void expulser(String raison) {
        expulse = true;
        System.out.println("Client expulsé (" + identite() + ") : " + raison);
    }

    public int compterEchecCode() {
        echecsCode++;
        if (echecsCode >= ECHECS_CODE_MAX) {
            expulser("trop de codes incorrects");
        }
        return echecsCode;
    }

    public void seDeconnecter() {
        serveur.retirer(this);
        canal.fermer();
    }

    private String identite() {
        return pseudo != null ? pseudo : canal.adresse();
    }

    public Joueur getJoueur() {
        return this.joueur;
    }

    public void setJoueur(Joueur joueur) {
        this.joueur = joueur;
    }

    public String getPseudo() {
        return this.pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public Salon getSalon() {
        return this.salon;
    }

    public void setSalon(Salon salon) {
        this.salon = salon;
    }
}
