package reseau;

import java.util.*;
import java.util.concurrent.*;

import modele.Carte;
import modele.EtatTour;
import modele.Jeu;
import modele.Joueur;
import modele.OptionsPartie;
import modele.TypeBot;

public class Salon {
    
    private final List<ClientJeu> clients = new ArrayList<>();
    private final int nbHumains;
    private final int nbBots;
    private final TypeBot niveauBots;
    private final OptionsPartie options;
    private Jeu jeu;
    private final ArrayList<ClientJeu> prets = new ArrayList<>();
    private final ScheduledExecutorService minuteur = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> delaiEnCours;
    private int numeroAttente = 0;
    private final Map<String, Joueur> jetons = new HashMap<>();
    public static final int DELAI_RETOUR = 120;
    private final Map<Joueur, Long> reservations = new HashMap<>();
    private final int id;
    private long finDuDelai;
    private final ServeurJeu serveur;
    private final String code;

    public Salon(ServeurJeu serveur, int id, int nbHumains, int nbBots, TypeBot niveauBots, OptionsPartie options, boolean prive) {
        this.serveur = serveur;
        this.id = id;
        this.nbHumains = nbHumains;
        this.nbBots = nbBots;
        this.niveauBots = niveauBots;
        this.options = options;
        this.jeu = new Jeu(options);
        this.code = prive ? GenerateurCode.generer() : null;
    }

    public int getId() {
        return this.id;
    }

    public synchronized void retirer(ClientJeu client, boolean reserver) {
        clients.remove(client);
        Joueur joueur = client.getJoueur();
        if (joueur == null) {
            return;
        }

        boolean partieCommencee = jeu.getNombreJoueurs() == nbHumains + nbBots;

        if (!resteDesHumains() && ( jeu.estFinie() || !partieCommencee )) {
            return;
        }

        System.out.println(joueur.getNom() + " est parti : un bot prend sa place au salon " + id);
        joueur.devenirBot(niveauBots);
        if (reserver) {
            reservations.put(joueur, System.currentTimeMillis() + DELAI_RETOUR * 1000L);
            minuteur.schedule(() -> serveur.verifierAbandon(this), DELAI_RETOUR ,TimeUnit.SECONDS);
        } else {
            jetons.values().remove(joueur);
        }
        diffuser(Protocole.encoderJoueurs(jeu));

        if (jeu.estFinie()) {
            prets.remove(client);
            lancerSiTousPrets();
            return;
        }
     }

    public synchronized void diffuser(String message) {
        for (ClientJeu client : clients) {
            if (client.getJoueur() != null) {
                client.envoyer(message);
            }
        }
    }

    public synchronized void recevoir(ClientJeu client, String ligne) {
        String commande = Protocole.commande(ligne);
        String donnees = Protocole.donnees(ligne);

        if (commande.equals("CARTE")) {
            traiterCarte(client, donnees);
        } else if (commande.equals("SERIE")) {
            traiterSerie(client, donnees);
        } else if (commande.equals("REJOUER")) {
            traiterRejouer(client);
        } else if (commande.equals("CHAT")) {
            traiterChat(client, donnees);
        } else {
            client.envoyer("ERREUR Commande inconnue : " + commande);
        }
    }

    public synchronized void entrer(ClientJeu client) {

        if (jeu.getNombreJoueurs() >= nbHumains) {
            client.envoyer("ERREUR La partie est complète");
            return;
        }
        for (int i = 0; i < jeu.getNombreJoueurs(); i++) {
            if (jeu.getJoueur(i).getNom().equalsIgnoreCase(client.getPseudo())) {
                client.envoyer("ERREUR Nom déjà pris");
                return;
            }
        }

        // 2. on l'accepte
        clients.add(client);
        client.setSalon(this);
        Joueur joueur = new Joueur(client.getPseudo(), false);
        jeu.ajouterJoueur(joueur);
        client.setJoueur(joueur);
        client.envoyer("SALON " + id);
        client.envoyer("BIENVENUE " + jeu.positionDe(joueur));
        if (estPrive()) {
            client.envoyer("CODE " + code);
        }
        donnerJeton(client, joueur);

        // MODIF v5.2 : chaque arrivée met à jour les noms chez tout le salon. 
        diffuser(Protocole.encoderJoueurs(jeu));

        // MODIF v5.2 : calcul le nombre de joueurs manquants
        int manquants = nbHumains - jeu.getNombreJoueurs();
        if (manquants > 0) {
            diffuser("ATTENTE " + manquants);
        }

        // 3. le dernier humain attendu est arrivé : on complète avec les bots, puis on prévient tout le monde
        if (jeu.getNombreJoueurs() == nbHumains) {
            for (int i = 1; i <= nbBots; i++) {
                jeu.ajouterJoueur(new Joueur("Bot " + i, true, niveauBots));
            }
            // liste complète, bots compris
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
        diffuser("DELAI " + options.getDelaiSerie());
        demarrerDelai(options.getDelaiSerie());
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
                client.envoyer("DELAI " + options.getDelaiCarte());
            }
        }
        demarrerDelai(options.getDelaiCarte());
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

    private void donnerJeton(ClientJeu client, Joueur joueur) {
        String jeton = UUID.randomUUID().toString();
        jetons.put(jeton, joueur);
        client.envoyer("JETON " + jeton);
    }

    public synchronized void traiterRetour(ClientJeu client, String jeton) {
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
        if (!reservationValable(limite)) {
            client.envoyer("ERREUR Trop tard : ta place a été donnée au bot");
            return;
        }

        reservations.remove(joueur);
        jetons.remove(jeton);
        
        joueur.redevenirHumain();
        clients.add(client);
        client.setJoueur(joueur);
        client.setSalon(this);
        client.setPseudo(joueur.getNom());
        client.envoyer("SALON " + id);
        client.envoyer("BIENVENUE " + jeu.positionDe(joueur));
        if (estPrive()) {
            client.envoyer("CODE " + code);
        }
        donnerJeton(client, joueur);                 // un NOUVEAU jeton
        System.out.println(joueur.getNom() + " est revenu au salon " + id);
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

    private int secondesRestantes() {
        long millisRestantes = finDuDelai - System.currentTimeMillis();
        return (int) Math.ceil(millisRestantes / 1000.0);
    }

    // MODIF v5.2 : niveau affiché seulement s'il y a des bots
    public String decrire() {
        String texte = formaterQuantite(nbHumains, "humain") + ", " + formaterQuantite(nbBots, "bot");
        if (nbBots > 0) {
            texte = texte + ", niveau " + niveauBots;
        }
        return texte + ", seuil " + options.getSeuil() + ", variante : " + (options.estVarianteTactique() ? "oui" : "non") + ", délais " + options.getDelaiCarte() + " s / " + options.getDelaiSerie() + " s" + (estPrive() ? ", privé" : "");
    }

    public synchronized String resumer() {
        return id + "," + Math.min(jeu.getNombreJoueurs(), nbHumains) + "/" + nbHumains + "," + nbBots + "," + niveauBots + "," + options.getSeuil() + "," + (options.estVarianteTactique() ? "oui" : "non") + (estPrive() ? ",oui" : ",non");
    }

    public synchronized boolean estAbandonne() {
        if (resteDesHumains()) {
            return false;
        }
        for (long limite : reservations.values()) {
            if (reservationValable(limite)) {
                return false;
            }
        }
        return true;
    }

    public synchronized void fermer() {
        arreterDelai();
        minuteur.shutdown();
        System.out.println("Salon " + id + " fermé");
    }

    public synchronized boolean possedeJeton(String jeton) {
        return jetons.containsKey(jeton);
    }

    public synchronized boolean aReserve(String pseudo) {
        for (Map.Entry<Joueur, Long> entree : reservations.entrySet()) {
            Joueur joueur = entree.getKey();
            long limite = entree.getValue();
            if (reservationValable(limite) && joueur.getNom().equalsIgnoreCase(pseudo + Joueur.SUFFIXE_BOT)) {
                return true;
            }
        }
        return false;
    }

    private boolean reservationValable(long limite) {
        return System.currentTimeMillis() < limite;
    }

    // MODIF v5.2 : Mise en place d'une méthode privee pour avoir le bonn mots pour la bonne quantité
    private static String formaterQuantite(int nombre, String mot) {
        return nombre + " " + mot + (nombre > 1 ? "s" : "");
    }

    public boolean estPrive() { return code != null; }

    public boolean verifierCode(String saisie) {
        if (!estPrive()) {
            return true;
        }

        if (saisie == null) {
            return false;
        }
        return code.equals(GenerateurCode.normaliser(saisie));
    }
}
