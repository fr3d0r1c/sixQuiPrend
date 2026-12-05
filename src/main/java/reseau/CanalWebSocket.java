package reseau;

import org.java_websocket.WebSocket;

public class CanalWebSocket implements Canal{
    private final WebSocket connexion;

    public CanalWebSocket(WebSocket connexion) {
        this.connexion = connexion;
    }

    @Override
    public void envoyer(String message) {
        if (connexion.isOpen()) {
            connexion.send(message);
        }
    }

    @Override public void fermer() { connexion.close(); }

    @Override
    public String adresse() {
        return connexion.getRemoteSocketAddress().getAddress().toString();
    }
}
