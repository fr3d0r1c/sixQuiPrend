package client;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import javafx.application.Platform;
import java.nio.charset.StandardCharsets;

public class Connexion {
    private final Socket socket;
    private final PrintWriter sortie;

    public Connexion(AdresseServeur adresse, Consumer<String> quandMessage) throws IOException {
        if (adresse.tls()) {
            socket = ouvrirTls(adresse);
        } else {
            socket = new Socket(adresse.hote(), adresse.port());
        }
        sortie = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader entree = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        Thread lecteur = new Thread(() -> {
            try {
                String ligne;
                while ((ligne = entree.readLine()) != null) {
                    final String message = ligne;  
                    Platform.runLater(() -> quandMessage.accept(message));    // exécuté par JavaFX
                }
            } catch (IOException e) {

            }
            Platform.runLater(() -> quandMessage.accept("DECONNECTE"));
        });
        lecteur.setDaemon(true);
        lecteur.start();
    }

    public void envoyer(String message) {
        sortie.println(message);
    }

    public void fermer() throws IOException {
        socket.close();
    }

    private static Socket ouvrirTls(AdresseServeur adresse) throws IOException {
        SSLSocket s = (SSLSocket) SSLSocketFactory.getDefault().createSocket(adresse.hote(), adresse.port());

        // vérifier que le certificat appartient bien à CE serveur, et pas seulement qu'il est valide
        SSLParameters parametres = s.getSSLParameters();
        parametres.setEndpointIdentificationAlgorithm("HTTPS");
        s.setSSLParameters(parametres);

        s.startHandshake();          // la négociation TLS tout de suite : un problème de certificat se voit à la connexion
        return s;
    }
}
