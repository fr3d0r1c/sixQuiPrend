package reseau;

import java.net.InetSocketAddress;

import org.java_websocket.*;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.util.Collections;
import java.util.List;
import org.java_websocket.drafts.Draft;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.extensions.IExtension;
import org.java_websocket.protocols.IProtocol;
import org.java_websocket.protocols.Protocol;

import java.nio.charset.*;

public class ServeurWebSocket extends WebSocketServer {
    private final ServeurJeu serveur;

    public ServeurWebSocket(int port, ServeurJeu serveur) {
        super(new InetSocketAddress(port), brouillonLimite());
        this.serveur = serveur;
    }

    private static List<Draft> brouillonLimite() {
        Draft_6455 brouillon = new Draft_6455(
            Collections.<IExtension>emptyList(),                     // aucune extension (pas de compression)
            Collections.<IProtocol>singletonList(new Protocol("")),  // aucun sous-protocole particulier
            Protocole.LONGUEUR_MAX_LIGNE);                            // taille max d'un message reçu, en octets
        return Collections.singletonList(brouillon);
    }

    @Override
    public void onStart() {
        System.out.println("WebSocket sur le port " + getPort());
    }

    @Override
    public void onOpen(WebSocket connexion, ClientHandshake poignee) {     // un navigateur se connecte
        ClientJeu client = new ClientJeu(new CanalWebSocket(connexion), serveur);
        if (!serveur.ajouter(client)) {
            connexion.send("ERREUR Serveur complet (" + ServeurJeu.MAX_CONNEXIONS + " connexions), réessaie plus tard");                     // le même message que pour TCP
            connexion.close();
            return;
        }
        connexion.setAttachment(client);       // on « accroche » le ClientJeu à sa connexion, pour le retrouver ensuite
    }

    @Override
    public void onMessage(WebSocket connexion, String message) {           // un message est arrivé, complet
        ClientJeu client = connexion.getAttachment();
        if (client == null) {
            return;
        }
        if (message.getBytes(StandardCharsets.UTF_8).length > Protocole.LONGUEUR_MAX_LIGNE) {        // la même limite que pour TCP
            client.expulser("Ligne trop longue (plus de " + Protocole.LONGUEUR_MAX_LIGNE + " octets)");
            connexion.close();
            return;
        }
        if (!client.recevoir(message)) {
            connexion.close();
        }
    }

    @Override
    public void onClose(WebSocket connexion, int code, String raison, boolean distant) {
        ClientJeu client = connexion.getAttachment();
        if (client != null) {
            client.seDeconnecter();             // le même chemin de sortie que pour TCP
        }
    }

    @Override
    public void onError(WebSocket connexion, Exception e) {
        System.out.println("Erreur WebSocket : " + e.getMessage());
    }
}