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
    private final Map<Integer, Salon> salons = new HashMap<>();          
    private int prochainId = 1;

    private static final int MAX_SALONS = 5;
    public static  final int MAX_CONNEXIONS = 20;
    private static final int PORT_WEB = 5556;

    public static void main(String[] args) throws IOException {
        new ServeurJeu().demarrer();
    }

    private void demarrer() throws IOException {
        try (ServerSocket serveur = new ServerSocket(PORT)) {
            System.out.println("Serveur de jeu sur le port " + PORT);
            new ServeurWebSocket(PORT_WEB, this).start();
            while (true) {
                Socket socket = serveur.accept();
                CanalTcp canal = new CanalTcp(socket);
                ClientJeu client = new ClientJeu(canal, this);
                if (!ajouter(client)) {
                    client.envoyer("ERREUR Serveur complet (" + MAX_CONNEXIONS + " connexions), réessaie plus tard");
                    canal.fermer();
                    continue;
                }
                canal.demarrer(client);
            }
        }
    }

    public synchronized boolean ajouter(ClientJeu client) {
        if (clients.size() >= MAX_CONNEXIONS) {
            return false;
        }
        clients.add(client);
        return true;
    }

    public synchronized void retirer(ClientJeu client) {
        clients.remove(client);
        Salon salon = client.getSalon();
        if (salon != null) {
            salon.retirer(client, true);
            supprimerSiAbandonne(salon);
        }
    }

    public synchronized void recevoir(ClientJeu client, String ligne) {
        String commande = Protocole.commande(ligne);
        String donnees = Protocole.donnees(ligne);
        
        if (client.getSalon() != null) {
            if (commande.equals("QUITTER")) {
                traiterQuitter(client);
            } else if (estCommandeDuHall(commande)) {
                client.envoyer("ERREUR Tu es dans le salon " + client.getSalon().getId() + " : envoie QUITTER pour revenir au hall");
            } else {
                client.getSalon().recevoir(client, ligne);
            }             
            return;
        }

        if (commande.equals("NOM")) {
            traiterNom(client, donnees);
        } else if (commande.equals("SALONS")) {
            traiterSalons(client);
        } else if (commande.equals("CREER")) {
            traiterCreer(client, donnees);
        } else if (commande.equals("REJOINDRE")) {
            traiterRejoindre(client, donnees);
        } else if (commande.equals("RETOUR")){
            traiterRetour(client, donnees);
        } else {
            client.envoyer("ERREUR Tu n'es dans aucun salon : choisis un pseudo avec NOM puis REJOINDRE");                // un message qui aide : que doit-il faire d'abord ?
        }
    }

    private boolean estCommandeDuHall(String commande) {
        return commande.equals("NOM") || commande.equals("SALONS") || commande.equals("CREER") || commande.equals("REJOINDRE") || commande.equals("RETOUR"); 
    }

    private boolean supprimerSiAbandonne(Salon salon) {
        if (salons.get(salon.getId()) != salon) {
            return false;
        }
        if (salon.estAbandonne()) {
            salons.remove(salon.getId(), salon);
            salon.fermer();
            // MODIF v5.2 : plus aucun salon : on repart du numéro 1
            if (salons.isEmpty()) {
                prochainId = 1;
            }
            diffuserSalons();
            return true;
        }
        return false;
    }

    public synchronized void verifierAbandon(Salon salon) {
        supprimerSiAbandonne(salon);
    }

    private void traiterRetour(ClientJeu client, String jeton) {
        if (client.getPseudo() != null) {
            client.envoyer("ERREUR RETOUR sert seulement juste après une reconnexion");
            return;
        }
        jeton = jeton.trim();
        for (Salon s : salons.values()) {
            if (s.possedeJeton(jeton)) {
                s.traiterRetour(client, jeton);
                return;
            }
        }
        client.envoyer("ERREUR Jeton invalide");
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
        for (Salon s : salons.values()) {
            if (s.aReserve(pseudo)) {
                client.envoyer("ERREUR Nom déjà pris");
                return;
            }
        }
        client.setPseudo(pseudo);
        client.envoyer("HALL");
        client.envoyer(encoderSalons());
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
            client.envoyer("ERREUR Syntaxe : REJOINDRE <numéro du salon>");
            return;
        }
        Salon salon = salons.get(id);
        if (salon == null) {
            client.envoyer("ERREUR Salon inconnu");
            return;
        }
        salon.entrer(client);
        diffuserSalons();
    }

    private void traiterCreer(ClientJeu client, String donnees) {
        if (client.getPseudo() == null) {
            client.envoyer("ERREUR Choisis d'abord un pseudo avec NOM");
            return;
        }

        if (salons.size() >= MAX_SALONS) {
            client.envoyer("ERREUR Le serveur a déjà " + MAX_SALONS + " salons : rejoins-en un, ou réessaie plus tard");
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
            Salon salon = new Salon(this, prochainId, nbHumains, nbBots, niveau, options);
            salons.put(prochainId, salon);
            prochainId++;
            System.out.println("Salon " + salon.getId() + " créé (" + salon.decrire() + ")");
            salon.entrer(client);
            diffuserSalons();
        } catch (IllegalArgumentException e) {
            client.envoyer("ERREUR Option invalide (niveaux possibles : " + Arrays.toString(TypeBot.values()) + ")");
        }
    }

    private String encoderSalons() {
        String texte = "SALONS";
        boolean premier = true;
        for (Salon s : salons.values()) {
            texte = texte + (premier ? " " : ";") + s.resumer();
            premier = false;
        }
        return texte;
    }

    private void traiterSalons(ClientJeu client) {
        client.envoyer(encoderSalons());
    }

    private void diffuserSalons() {
        String texte = encoderSalons();
        for (ClientJeu c : clients) {
            if (c.getPseudo() != null && c.getSalon() == null) {
                c.envoyer(texte);
            }
        }
    }

    private void traiterQuitter(ClientJeu client) {
        Salon salon = client.getSalon();

        salon.retirer(client, false);

        client.setJoueur(null);
        client.setSalon(null);

        client.envoyer("HALL");
        if (!supprimerSiAbandonne(salon)) {
            client.envoyer(encoderSalons());
        }
    }
}