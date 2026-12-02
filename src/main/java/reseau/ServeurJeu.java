package reseau;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import modele.OptionsPartie;
import modele.TypeBot;

public class ServeurJeu {
    private static final int PORT = 5555;
    private final List<ClientJeu> clients = new ArrayList<>();
    private final Map<Integer, Salon> salons = new HashMap<>();                                   // un seul pour l'instant
    private int prochainId = 1;

    public static void main(String[] args) throws IOException {
        new ServeurJeu().demarrer();
    }

    private void demarrer() throws IOException {
        try (ServerSocket serveur = new ServerSocket(PORT)) {
            System.out.println("Serveur de jeu sur le port " + PORT);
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
    }

    public synchronized void retirer(ClientJeu client) {
        clients.remove(client);
        if (client.getSalon() != null) {
            client.getSalon().retirer(client);
        }
    }

    public synchronized void recevoir(ClientJeu client, String ligne) {
        if (client.getSalon() != null) {
            client.getSalon().recevoir(client, ligne);             
            return;
        }

        String commande = Protocole.commande(ligne);
        String donnees = Protocole.donnees(ligne);
        if (commande.equals("NOM")) {
            traiterNom(client, donnees);
        } else if (commande.equals("REJOINDRE")) {
            traiterRejoindre(client, donnees);
        } else if (commande.equals("CREER")) {
            traiterCreer(client, donnees);
        } else if (commande.equals("SALONS")) {
            traiterSalons(client);
        } else {
            client.envoyer("ERREUR Tu n'es dans aucun salon : choisis un pseudo avec NOM puis REJOINDRE");                // un message qui aide : que doit-il faire d'abord ?
        }
    }

    private void traiterNom(ClientJeu client, String pseudo) {
        // 1. les refus
        if (pseudo.isEmpty() || pseudo.length() > 15 || pseudo.contains(";")) {
            client.envoyer("ERREUR Pseudo invalide (1 à 15 caractères, sans ;)");
            return;
        }
        if (client.getPseudo() != null) {
            client.envoyer("ERREUR Tu as déjà un pseudo");
            return;
        }
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getPseudo() != null && clients.get(i).getPseudo().equalsIgnoreCase(pseudo)) {
                client.envoyer("ERREUR Nom déjà pris");
                return;
            }
        }
        client.setPseudo(pseudo);
        client.envoyer("HALL");
    }

    private void traiterRejoindre(ClientJeu client, String donnees) {
        if (client.getPseudo() == null) {
            client.envoyer("ERREUR Choisis d'abord un pseudo avec NOM");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(donnees);
        } catch (NumberFormatException e) {
            client.envoyer("ERREUR Syntaxe : REJOINDRE <nuémro du salon>");
            return;
        }
        Salon salon = salons.get(id);
        if (salon == null) {
            client.envoyer("ERREUR Salon inconnu");
            return;
        }
        salon.entrer(client);
    }

    private void traiterCreer(ClientJeu client, String donnees) {
        if (client.getPseudo() == null) {
            client.envoyer("ERREUR Choisis d'abord un pseudo avec NOM");
            return;
        }
        
        String[] morceaux = donnees.split(" ");
        if (morceaux.length < 2) {
            client.envoyer("ERREUR Syntaxe : CREER <humains> <bots> [niveau] [seuil] [variante]");
            return;
        }

        try {
            int nbHumains = Integer.parseInt(morceaux[0]);
            int nbBots = Integer.parseInt(morceaux[1]);

            int total = nbHumains + nbBots;

            if (nbHumains < 1 || nbBots < 0 || total < 2 || total > 10) {
                client.envoyer("ERREUR 1 humain minimum, 2 à 10 joueurs au total");
                return;
            }

            TypeBot niveau = TypeBot.MOYEN;
            int seuil = OptionsPartie.SEUIL_DEFAUT;
            boolean variante = false;
            if (morceaux.length > 2) {
                niveau = TypeBot.valueOf(morceaux[2].toUpperCase());
            }
            if (morceaux.length > 3) {
                seuil = Integer.parseInt(morceaux[3]);
            }
            if (morceaux.length > 4) {
                variante = morceaux[4].equalsIgnoreCase("variante");
            }
            OptionsPartie options = new OptionsPartie(seuil, variante);
            Salon salon = new Salon(prochainId, nbHumains, nbBots, niveau, options);
            salons.put(prochainId, salon);
            prochainId++;
            System.out.println("Salon " + salon.getId() + " crée (" + salon.decrire() + ")");
            salon.entrer(client);
        } catch (IllegalArgumentException e) {
            client.envoyer("ERREUR Option invalide (niveaux possibles : " + Arrays.toString(TypeBot.values()) + ")");
        }
    }

    private void traiterSalons(ClientJeu client) {
        String texte = "SALONS";
        boolean premier = true;
        for (Salon s : salons.values()) {
            texte = texte + (premier ? " " : ";") + s.resumer();
            premier = false;
        }
        client.envoyer(texte);
    }
}