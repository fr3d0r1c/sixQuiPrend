package reseau;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import modele.Joueur;
import java.nio.charset.StandardCharsets;
import java.io.OutputStreamWriter;

public class ClientJeu implements Runnable {
    private final Socket socket;
    private final ServeurJeu serveur;
    private final PrintWriter sortie;
    private Joueur joueur;
    private String pseudo;
    private Salon salon;

    private static final int RAFALE_MESSAGES = 10;
    private static final double MESSAGES_PAR_SECONDE = 5;
    private static final int AVERTISSEMENTS_MAX = 10;
    private static final double AVERTISSEMENTS_PAR_SECONDE = 1;

    private final LimiteDebit debit = new LimiteDebit(RAFALE_MESSAGES, MESSAGES_PAR_SECONDE);
    private final LimiteDebit patience = new LimiteDebit(AVERTISSEMENTS_MAX, AVERTISSEMENTS_PAR_SECONDE);

    public ClientJeu(Socket socket, ServeurJeu serveur) throws IOException {
        this.socket = socket;
        this.serveur = serveur;
        this.sortie = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true); // existe
                                                                                                                       // AVANT
                                                                                                                       // que
                                                                                                                       // le
                                                                                                                       // client
                                                                                                                       // soit
                                                                                                                       // visible
                                                                                                                       // des
                                                                                                                       // autres
    }

    public void envoyer(String message) {
        sortie.println(message);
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

    @Override
    public void run() {
        try {
            LecteurLignes lecteur = new LecteurLignes(socket.getInputStream(), Protocole.LONGUEUR_MAX_LIGNE);

            String ligne;
            while ((ligne = lecteur.lireLigne()) != null) {
                if (!debit.autoriser()) {
                    if (!patience.autoriser()) {
                        System.out.println("Client expulsé (" + identite() + ") : trop de messages");
                        return;
                    }
                    envoyer("ERREUR Trop de messages, ralentis");
                    continue;
                }
                try {
                    serveur.recevoir(this, ligne);
                } catch (RuntimeException e) {
                    // un bug du serveur : on le journalise, on prévient le client, et on CONTINUE
                    System.out.println("Erreur en traitant « " + ligne + " » :");
                    e.printStackTrace();
                    envoyer("ERREUR Problème au niveau du serveur");
                }
            }
        } catch (LigneTropLongueException e) {
            System.out.println("Client expulsé (" + identite() + ") : " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Connexion perdue : " + e.getMessage());
        } finally {
            serveur.retirer(this);
            try {
                socket.close();
            } catch (IOException e) {
                // déjà fermé : rien à faire
            }
        }
    }

    private String identite() {
        return (pseudo != null ? pseudo : socket.getInetAddress().toString());
    }
}
