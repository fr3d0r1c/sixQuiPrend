package reseau;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.*;

import modele.Carte;
import modele.EtatTour;
import modele.Jeu;
import modele.Joueur;
import modele.OptionsPartie;
import modele.TypeBot;

public class ServeurJeu {
    private static final int PORT = 5555;
    
    private final List<ClientJeu> clients = new ArrayList<>();

    private final int nbHumains;
    private final int nbBots;
    private final TypeBot niveauBots;
    private final OptionsPartie options;
    private Jeu jeu;
    private final ArrayList<ClientJeu> prets = new ArrayList<>();

    public static final int DELAI_CARTE = 30;
    public static final int DELAI_SERIE = 15;

    private final ScheduledExecutorService minuteur = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> delaiEnCours;
    private int numeroAttente = 0;

    private final Map<String, Joueur> jetons = new HashMap<>();

    public static final int DELAI_RETOUR = 120;

    private final Map<Joueur, Long> reservations = new HashMap<>();

    private long finDuDelai;

    public ServeurJeu(int nbHumains, int nbBots, TypeBot niveauBots, OptionsPartie options) {
        this.nbHumains = nbHumains;
        this.nbBots = nbBots;
        this.niveauBots = niveauBots;
        this.options = options;
        this.jeu = new Jeu(options);
    }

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
                + " (" + nbHumains + " humains, " + nbBots + " bots, " + "niveau " + niveauBots + ", seuil " + options.getSeuil() + ", variante : " + (options.estVarianteTactique() ? "oui" : "non") + ")");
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
        Joueur joueur = client.getJoueur();
        if (joueur == null) {
            return;
        }

        boolean partieCommencee = jeu.getNombreJoueurs() == nbHumains + nbBots;

        if (!resteDesHumains() && ( jeu.estFinie() || !partieCommencee )) {
            reinitialiser();
            return;
        }

        System.out.println(joueur.getNom() + " est parti : un bot prend sa place");
        joueur.devenirBot(niveauBots);
        reservations.put(joueur, System.currentTimeMillis() + DELAI_RETOUR * 1000L);
        diffuser(Protocole.encoderJoueurs(jeu));

        if (!resteDesHumains()) {
            minuteur.schedule(() -> verifierAbandon(), DELAI_RETOUR ,TimeUnit.SECONDS);
        }

        if (jeu.estFinie()) {
            prets.remove(client);
            lancerSiTousPrets();
            return;
        }
     }

    public synchronized void diffuser(String message) {
        System.out.println(message);
        for (ClientJeu client : clients) {
            if (client.getJoueur() != null) {
                client.envoyer(message);
            }
        }
    }

    public synchronized void recevoir(ClientJeu client, String ligne) {
        String commande = Protocole.commande(ligne);
        String donnees = Protocole.donnees(ligne);

        if (commande.equals("NOM")) {
            traiterNom(client, donnees);
        } else if (commande.equals("CARTE")) {
            traiterCarte(client, donnees);
        } else if (commande.equals("SERIE")) {
            traiterSerie(client, donnees);
        } else if (commande.equals("REJOUER")) {
            traiterRejouer(client);
        } else if (commande.equals("CHAT")) {
            traiterChat(client, donnees);
        } else if (commande.equals("RETOUR")){
            traiterRetour(client, donnees);
        } else {
            client.envoyer("ERREUR Commande inconnue : " + commande);
        }
    }

    private void traiterNom(ClientJeu client, String pseudo) {
        // 1. les refus
        if (pseudo.isEmpty() || pseudo.length() > 15 || pseudo.contains(";")) {
            client.envoyer("ERREUR Pseudo invalide (1 à 15 caractères, sans ;)");
            return;
        }
        if (client.getJoueur() != null) {
            client.envoyer("ERREUR Tu as déjà un pseudo");
            return;
        }
        if (jeu.getNombreJoueurs() >= nbHumains) {
            client.envoyer("ERREUR La partie est complète");
            return;
        }
        for (int i = 0; i < jeu.getNombreJoueurs(); i++) {
            if (jeu.getJoueur(i).getNom().equalsIgnoreCase(pseudo)) {
                client.envoyer("ERREUR Nom déjà pris");
                return;
            }
        }

        // 2. on l'accepte
        Joueur joueur = new Joueur(pseudo, false);
        jeu.ajouterJoueur(joueur);
        client.setJoueur(joueur);
        client.envoyer("BIENVENUE " + jeu.positionDe(joueur));

        donnerJeton(client, joueur);

        // 3. le dernier humain attendu est arrivé : on complète avec les bots, puis on prévient tout le monde
        if (jeu.getNombreJoueurs() == nbHumains) {
            for (int i = 1; i <= nbBots; i++) {
                jeu.ajouterJoueur(new Joueur("Bot " + i, true, niveauBots));
            }
            diffuser(Protocole.encoderJoueurs(jeu));
             demarrerManche();
        }
    }

    private void traiterChat(ClientJeu client, String texte) {
        if (client.getJoueur() == null) {
            client.envoyer("ERREUR Envoie d'abord ton pseudo avec NOM");
            return;
        }
        texte = texte.trim();
        if (texte.isEmpty()) {
            client.envoyer("ERREUR Message vide");
            return;
        }
        if (texte.length() > FiltreChat.LONGUEUR_MAX) {
            client.envoyer("ERREUR Message trop long (" + FiltreChat.LONGUEUR_MAX + " caractères au maximum)");
            return;
        }

        String propre = FiltreChat.censurer(texte);
        int position = jeu.positionDe(client.getJoueur());
        diffuser("CHAT " + position + " " + propre);
    }

    private void traiterRejouer(ClientJeu client) {
        if (!jeu.estFinie()) {
            client.envoyer("ERREUR La partie n'est pas terminée");
            return;
        }
        if (prets.contains(client)) {
            return;
        }
        prets.add(client);
        lancerSiTousPrets();
    }

    private void lancerSiTousPrets() {
        if (prets.isEmpty()) {
            return;
        }
        
        for (ClientJeu c : clients) {
            if (c.getJoueur() != null && !prets.contains(c)) {
                return;
            }
        }
        nouvellePartie();
    }

    private void nouvellePartie() {
        Jeu ancien = jeu;
        jeu = new Jeu(options);
        jetons.clear();
        prets.clear();
        reservations.clear();

        for (int i = 0; i < ancien.getNombreJoueurs(); i++) {
            Joueur avant = ancien.getJoueur(i);
            ClientJeu client = clientDe(avant);
            Joueur apres;
            if (client != null) {
                apres = new Joueur(avant.getNom(), false);
                client.setJoueur(apres);
                donnerJeton(client, apres);
            } else {
                apres = new Joueur(avant.getNom(), true, niveauBots);
            }
            jeu.ajouterJoueur(apres);
        }

        diffuser("NOUVELLE_PARTIE");
        diffuser(Protocole.encoderJoueurs(jeu));
        demarrerManche();
    }

    private void demarrerManche() {
        jeu.preparerManche();

        diffuser(Protocole.encoderSeries(jeu));
        diffuser(Protocole.encoderScores(jeu));

        for (ClientJeu client : clients) {
            Joueur joueur = client.getJoueur();
            if (joueur != null) {
                client.envoyer(Protocole.encoderMain(joueur.getMain()));
            }
        }
        demanderCartes();
    }

    private void traiterCarte(ClientJeu client, String donnees) {
        Joueur joueur = client.getJoueur();

        // 1. les refus
        if (joueur == null) {
            client.envoyer("ERREUR Envoie d'abord ton pseudo avec NOM");
            return;
        }
        if (jeu.estTourEnCours()) {
            client.envoyer("ERREUR Un tour est déjà en cours");
            return;
        }
        if (jeu.aChoisi(joueur)) {
            client.envoyer("ERREUR Tu as déjà choisi ta carte pour ce tour");
            return;
        }

        int valeur;
        try {
            valeur = Integer.parseInt(donnees);
        } catch (NumberFormatException e) {
            client.envoyer("ERREUR " + donnees + " n'est pas un numéro de carte");
            return;
        }

        int position = joueur.getMain().trouverCarte(valeur);
        if (position == -1) {
            client.envoyer("ERREUR Cette carte n'est pas dans ta main");
            return;
        }

        // 2. on l'accepte : la carte quitte la main, et elle est mémorisée
        Carte carte = joueur.getMain().prendreUneCarte(position);
        jeu.choisirCarte(joueur, carte);
        client.envoyer(Protocole.encoderMain(joueur.getMain()));   // sa main, sans la carte jouée

        // 3. le dernier humain vient de choisir : on joue le tour
        if (jeu.tousLesHumainsOntChoisi()) {
            arreterDelai();
            jeu.preparerTour();
            resoudreTour();
        }
    }

    private void resoudreTour() {
        EtatTour etat = jeu.poserProchaineCarte();

        // tant que des cartes sont posées : on prévient tout le monde, carte par carte
        while (etat == EtatTour.CARTE_POSEE) {
            annoncerDerniereEtape();
            etat = jeu.poserProchaineCarte();
        }

        // l'état complet, pour que tout le monde soit synchronisé
        diffuser(Protocole.encoderSeries(jeu));
        diffuser(Protocole.encoderScores(jeu));

        if (etat == EtatTour.ATTENTE_CHOIX) {
            demanderChoixSerie();
        }  else if (jeu.estMancheFinie()) {
            finirManche();
        } else {
            demanderCartes();
        }
    }

    private void demanderChoixSerie() {
        Joueur choisisseur = jeu.getJoueurQuiDoitChoisir();
        int position = jeu.positionDe(choisisseur);

        for (ClientJeu client : clients) {
            if (client.getJoueur() == choisisseur) {
                client.envoyer("CHOISIS_SERIE");
            } else if (client.getJoueur() != null) {
                client.envoyer("ATTENTE_SERIE " + position);
            }
        }
        diffuser("DELAI " + DELAI_SERIE);
        demarrerDelai(DELAI_SERIE);
    }

    private void annoncerDerniereEtape() {
        diffuser("POSE " + jeu.positionDe(jeu.getDernierPoseur()) + " " + jeu.getDerniereCartePosee().getValeur());
        if (jeu.getDernierRamasseur() != null) {
             diffuser("RAMASSE " + jeu.positionDe(jeu.getDernierRamasseur()) + " " + jeu.getDernierGain());
        }
        diffuser(Protocole.encoderSeries(jeu));
        diffuser(Protocole.encoderScores(jeu));
    }

    private void traiterSerie(ClientJeu client, String donnees) {
        Joueur joueur = client.getJoueur();

        // 1. les refus
        if (joueur == null) {
            client.envoyer("ERREUR Envoie d'abord ton pseudo avec NOM");
            return;
        }
        if (!jeu.attendChoixSerie()) {
            client.envoyer("ERREUR Aucun choix de série n'est attendu pour l'instant");
            return;
        }
        if (joueur != jeu.getJoueurQuiDoitChoisir()) {
            client.envoyer("ERREUR Ce n'est pas à toi de choisir la série");
            return;
        }

        int numero;
        try {
            numero = Integer.parseInt(donnees);
        } catch (NumberFormatException e) {
            client.envoyer("ERREUR " + donnees + " n'est pas un numéro de série");
            return;
        }
        if (numero < 0 || numero > 3) {
            client.envoyer("ERREUR Mauvais numéro de série");
            return;
        }

        arreterDelai();
        jeu.ramasserPourHumain(numero);
        annoncerDerniereEtape();
        resoudreTour();
    }

    public static String encoderClassement(Jeu jeu) {
        Joueur[] classement = jeu.getClassement();
        String texte = "FIN_PARTIE ";
        for (int i=0; i < classement.length; i++) {
            if (i>0) {
                texte = texte + ";";
            }
            texte = texte + jeu.positionDe(classement[i]);
        }
        return texte;
    }

    private void finirManche() {
        jeu.terminerManche();
        diffuser(Protocole.encoderScores(jeu));
        diffuser("FIN_MANCHE");

        if (jeu.estFinie()) {
            arreterDelai();
            diffuser(Protocole.encoderClassement(jeu));
        } else {
            demarrerManche();
        }
    }

    private ClientJeu clientDe(Joueur joueur) {
        for (ClientJeu c : clients) {
            if (c.getJoueur() == joueur) {
                return c;
            }
        }
        return null;
    }

    private void demanderCartes() {
        for (ClientJeu client : clients) {
            if (client.getJoueur() != null) {
                client.envoyer("A_TOI_DE_JOUER");
                client.envoyer("DELAI " + DELAI_CARTE);
            }
        }
        demarrerDelai(DELAI_CARTE);
    }
    
    private void demarrerDelai(int secondes) {
        arreterDelai();
        int numero = numeroAttente;
        finDuDelai = System.currentTimeMillis() + secondes * 1000L;
        delaiEnCours = minuteur.schedule(() -> delaiEcoule(numero), secondes, TimeUnit.SECONDS);
    }

    private void arreterDelai() {
        numeroAttente++;
        if (delaiEnCours != null) {
            delaiEnCours.cancel(false);
        }
    }

    private synchronized void delaiEcoule(int numero) {
        if (numero != numeroAttente) {
            return;
        }

        if (jeu.attendChoixSerie()) {
            Joueur choisisseur = jeu.getJoueurQuiDoitChoisir();
            int serie = jeu.trouverSerieMoinsChere();
            jeu.ramasserPourHumain(serie);
            ClientJeu client = clientDe(choisisseur);
            if (client != null) {
                client.envoyer("ERREUR Temps écoulé : la série la moins chère a été ramassée pour toi");

            }
            annoncerDerniereEtape();
            resoudreTour();
            return;
        }

        for (ClientJeu client : clients) {
            Joueur joueur = client.getJoueur();
            if (joueur != null && !jeu.aChoisi(joueur)) {
                Carte carte = TypeBot.MOYEN.creerStrategie().choisirCarte(joueur, jeu);
                jeu.choisirCarte(joueur, carte);
                client.envoyer(Protocole.encoderMain(joueur.getMain()));
                client.envoyer("ERREUR Temps écoulé : une carte a été jouée pour toi");
            }
        }

        if (jeu.tousLesHumainsOntChoisi()) {
            arreterDelai();
            jeu.preparerTour();
            resoudreTour();
        }
    }

    private boolean resteDesHumains() {
        for (ClientJeu c : clients) {
            if (c.getJoueur() != null) {
                return true;
            }
        }
        return false;
    }

    private void reinitialiser() {
        arreterDelai();
        jeu = new Jeu(options);
        prets.clear();
        jetons.clear();
        reservations.clear();
        System.out.println("Plus aucun joueur : le serveur attend une nouvelle partie");
    }

    private void donnerJeton(ClientJeu client, Joueur joueur) {
        String jeton = UUID.randomUUID().toString();
        jetons.put(jeton, joueur);
        client.envoyer("JETON " + jeton);
    }

    private void traiterRetour(ClientJeu client, String jeton) {
        if (client.getJoueur() != null) {
            client.envoyer("ERREUR Tu es déjà dans la partie");
            return;
        }
        Joueur joueur = jetons.get(jeton);
        if (joueur == null) {
            client.envoyer("ERREUR Jeton invalide");
            return;
        }
        Long limite = reservations.get(joueur);
        if (limite == null) {
            client.envoyer("ERREUR Ce joueur est déjà connecté");
            return;
        }
        if (System.currentTimeMillis() > limite) {
            client.envoyer("ERREUR Trop tard : ta place a été donnée au bot");
            return;
        }

        reservations.remove(joueur);
        jetons.remove(jeton); 
        joueur.redevenirHumain();
        client.setJoueur(joueur);
        client.envoyer("BIENVENUE " + jeu.positionDe(joueur));
        donnerJeton(client, joueur);                 // un NOUVEAU jeton
        System.out.println(joueur.getNom() + " est revenu");
        diffuser(Protocole.encoderJoueurs(jeu)); 

        client.envoyer(Protocole.encoderSeries(jeu));
        client.envoyer(Protocole.encoderScores(jeu));
        client.envoyer(Protocole.encoderMain(joueur.getMain()));
        if (jeu.estFinie()) {
            client.envoyer(Protocole.encoderClassement(jeu));
        } else if (jeu.attendChoixSerie()) {
            if (client.getJoueur() == jeu.getJoueurQuiDoitChoisir()) {
                client.envoyer("CHOISIS_SERIE");
            } else {
                client.envoyer("ATTENTE_SERIE " + jeu.positionDe(jeu.getJoueurQuiDoitChoisir()));
            }
            client.envoyer("DELAI " + secondesRestantes());
        } else if (!jeu.estTourEnCours() && !jeu.aChoisi(joueur)) {
            client.envoyer("A_TOI_DE_JOUER");
            client.envoyer("DELAI " + secondesRestantes());
        }
    }

    private synchronized void verifierAbandon() {
        if (resteDesHumains()) {
            return;
        }
        for (long limite : reservations.values()) {
            if (System.currentTimeMillis() < limite) {
                return;
            }
        }
        reinitialiser();
    }

    private int secondesRestantes() {
        long millisRestantes = finDuDelai - System.currentTimeMillis();
        return (int) Math.ceil(millisRestantes / 1000.0);
    }
}
