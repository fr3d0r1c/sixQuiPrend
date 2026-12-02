package reseau;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import modele.OptionsPartie;
import modele.TypeBot;

public class ServeurJeu {
    private static final int PORT = 5555;
    private final List<ClientJeu> clients = new ArrayList<>();   // TOUS les connectés
    private final Salon salon;                                   // un seul pour l'instant

    public ServeurJeu(int nbHumains, int nbBots, TypeBot niveauBots, OptionsPartie options) {
        this.salon = new Salon(nbHumains, nbBots, niveauBots, options);
    }

    // main et demarrer : inchangés

    public static void main(String[] args) throws IOException {
        int nbHumains = Integer.parseInt(args[0]);
        int nbBots = Integer.parseInt(args[1]);

        TypeBot niveau = TypeBot.MOYEN;
        int seuil = OptionsPartie.SEUIL_DEFAUT;
        boolean variante = false;
        OptionsPartie options;

        try {
            if (args.length > 2) {
            niveau = TypeBot.valueOf(args[2].toUpperCase());
            }
            if (args.length > 3) {
              seuil = Integer.parseInt(args[3]);
            }
            if (args.length > 4) {
                variante = args[4].equalsIgnoreCase("variante");
            }
            options = new OptionsPartie(seuil, variante);
        } catch (IllegalArgumentException e) {
            System.out.println("Option invalide : " + e.getMessage());
            System.out.println("Niveaux possibles : " + java.util.Arrays.toString(TypeBot.values()));
            return;
        }

        new ServeurJeu(nbHumains, nbBots, niveau, options).demarrer();
    }

    private void demarrer() throws IOException {
        try (ServerSocket serveur = new ServerSocket(PORT)) {
            System.out.println("Serveur de jeu sur le port " + PORT
                + " (" + salon.decrire() + ")");
            while (true) {
                Socket socket = serveur.accept();
                ClientJeu client = new ClientJeu(socket, this);
                ajouter(client);
                new Thread(client).start();
            }
        }
    }

    public synchronized void ajouter(ClientJeu client) {
        clients.add(client);
        salon.ajouter(client);                          // le salon doit aussi le connaître
    }

    public synchronized void retirer(ClientJeu client) {
        clients.remove(client);
        salon.retirer(client);                          // le salon gère le départ
    }

    public synchronized void recevoir(ClientJeu client, String ligne) {
        salon.recevoir(client, ligne);                          // tout est transmis au salon
    }
}