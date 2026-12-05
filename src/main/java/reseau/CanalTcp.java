package reseau;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class CanalTcp implements Canal, Runnable {
    private final Socket socket;
    private final PrintWriter sortie;
    private ClientJeu client;
    
    public CanalTcp(Socket socket) throws IOException {
        this.socket = socket;
        this.sortie = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true); // existe
    }

    @Override public void envoyer(String message) { sortie.println(message); }
    @Override public void fermer() { try { socket.close(); } catch (IOException e) {} }
    @Override public String adresse() { return socket.getInetAddress().toString(); }

    public void demarrer(ClientJeu client) {
        this.client = client;
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            LecteurLignes lecteur = new LecteurLignes(socket.getInputStream(), Protocole.LONGUEUR_MAX_LIGNE);
            String ligne;
            while ((ligne = lecteur.lireLigne()) != null) {
                if (!client.recevoir(ligne)) {        // false : le client vient d'être expulsé
                    return;
                }
            }
        } catch (LigneTropLongueException e) {
            client.expulser(e.getMessage());
        } catch (IOException e) {
            System.out.println("Connexion perdue : " + e.getMessage());
        } finally {
            client.seDeconnecter();
        }
    }
}
