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

    private static final Set<String> CLES_CREER = Set.of("humains", "bots", "niveau", "seuil", "variante", "delaicarte", "delaiserie", "prive");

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

        String[] morceaux = donnees.trim().split(" +");
        int id;
        try {
            id = Integer.parseInt(morceaux[0]);
        } catch (NumberFormatException e) {
            client.envoyer("ERREUR Syntaxe : REJOINDRE <numéro du salon> [code]");
            return;
        }
        
        String code = morceaux.length > 1 ? morceaux[1] : null;
        
        Salon salon = salons.get(id);
        
        if (salon == null) {
            client.envoyer("ERREUR Salon inconnu");
            return;
        }

        if (!salon.verifierCode(code)) {
            if (code == null) {
                client.envoyer("ERREUR Le salon " + id + " est privé : REJOINDRE " + id + " <code>");
                return;
            }
            int echecs = client.compterEchecCode();
            System.out.println(client.getPseudo() + " : code incorrect pour le salon " + id + " (" + echecs + "/" + ClientJeu.ECHECS_CODE_MAX + ")");
            client.envoyer("ERREUR Code incorrect (" + echecs + "/" + ClientJeu.ECHECS_CODE_MAX + ")");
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

        try {
            Map<String, String> options = donnees.contains("=") ? Protocole.decoderOptions(donnees, CLES_CREER)
                                                                : ancienFormat(donnees);

            if (!options.containsKey("humains") || !options.containsKey("bots")) {
                throw new IllegalArgumentException("humains et bots sont obligatoires : CREER humains=2 bots=1");
            }

            int nbHumains = lireEntier(options, "humains", 1);
            int nbBots    = lireEntier(options, "bots", 0);
            String texteNiveau = options.getOrDefault("niveau", "MOYEN").toUpperCase(); 
            TypeBot niveau;
            try {
                niveau = TypeBot.valueOf(texteNiveau);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("niveau inconnu : " + texteNiveau + " (possibles : " + Arrays.toString(TypeBot.values()) + ")");
            }
            
            int seuil     = lireEntier(options, "seuil", OptionsPartie.SEUIL_DEFAUT);
            int delaiCarte = lireEntier(options, "delaicarte", OptionsPartie.DELAI_CARTE_DEFAUT);
            int delaiSerie = lireEntier(options, "delaiserie", OptionsPartie.DELAI_SERIE_DEFAUT);

            boolean variante = lireOuiNon(options, "variante");

            int total = nbHumains + nbBots;

            if (nbHumains < 1 || nbBots < 0 || total < 2 || total > 10) {
                client.envoyer("ERREUR 1 humain minimum, 2 à 10 joueurs au total");
                return;
            }

            boolean prive = lireOuiNon(options, "prive");
            
            OptionsPartie parametres = new OptionsPartie(seuil, variante, delaiCarte, delaiSerie);
            Salon salon = new Salon(this, prochainId, nbHumains, nbBots, niveau, parametres, prive);
            salons.put(prochainId, salon);
            prochainId++;
            System.out.println("Salon " + salon.getId() + " créé (" + salon.decrire() + ")");
            salon.entrer(client);
            diffuserSalons();
        } catch (IllegalArgumentException e) {
            client.envoyer("ERREUR " + e.getMessage());
        }
    }

    private Map<String, String> ancienFormat(String donnees) {
        String[] morceaux = donnees.trim().split(" +");
        Map<String, String> options = new HashMap<>();
        options.put("humains", morceaux[0]);
        if (morceaux.length > 1) {
            options.put("bots", morceaux[1]);
        }
        if (morceaux.length > 2) {
            options.put("niveau", morceaux[2]);
        }
        if (morceaux.length > 3) {
            options.put("seuil", morceaux[3]);
        }
        if (morceaux.length > 4) {
            options.put("variante", (morceaux[4].equals("variante") ? "oui" : "non"));
        }
        return options;
    }

    private static int lireEntier(Map<String, String> options, String cle, int defaut) {
        String texte = options.get(cle);
        if (texte == null) {
            return defaut;
        }
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(cle + " doit être un nombre : " + texte);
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

    private static boolean lireOuiNon(Map<String, String> options, String cle) {
        String texte = options.getOrDefault(cle, "non");
        if (!texte.equals("oui") && !texte.equals("non")) {
            throw new IllegalArgumentException(cle + " : oui ou non (reçu : " + texte + ")");
        }
        return texte.equals("oui");
    }
}