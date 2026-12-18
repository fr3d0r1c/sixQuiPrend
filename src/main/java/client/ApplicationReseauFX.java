package client;

import java.io.IOException;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;        // attention à l'import automatique de VS Code !
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modele.Carte;
import modele.Historique;
import reseau.Protocole;
import reseau.Salon;
import vue.*;
import javafx.scene.layout.StackPane;
import javafx.scene.input.*;
import java.util.ArrayDeque;

import javax.net.ssl.SSLException;

import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.scene.layout.HBox;

public class ApplicationReseauFX extends Application {

    private Stage fenetre;
    private Connexion connexion;
    private final EtatClient etat = new EtatClient();

    private Label statut;          // écran de connexion
    private Label info;            // écran de jeu
    private PlateauVue plateau;    // null tant que l'écran de jeu n'existe pas
    private MainVue mainVue;
    private ScoresVue scores;
    private StackPane racineJeu;

    private int numeroManche = 0;
    private int numeroTour = 0;
    private boolean mancheACommencer = true;

    private Sons sons;
    private Historique historique;
    private HistoriqueVue historiqueVue;

    private Label chrono;
    private Timeline decompte;
    private long finDuDelai;

    // ===== la file d'attente des messages =====
    private final ArrayDeque<String> file = new ArrayDeque<>();
    private boolean enPause = false;

    private int valeurAAnimer = -1;
    private int ramasseur = -1;
    private int gain = 0;

    private int poseurAAnimer = -1;

    private boolean deconnecte = false;

    private FinPartieVue fin;

    private AdresseServeur serveur;            // retenue à la connexion, pour pouvoir se reconnecter
    private Timeline reconnexion;
    private long finReconnexion;       // au-delà, la réservation du serveur a expiré
    private static final int INTERVALLE_RECONNEXION = 3;

    private HallVue hall;
    private String pseudo;

    

    @Override
    public void start(Stage fenetre) {
        this.fenetre = fenetre;
        sons = new Sons();
        fenetre.setTitle("Six qui prend - en ligne");
        fenetre.setScene(creerEcranConnexion());
        fenetre.show();
    }

    // ===== ÉCRAN 1 : la connexion =====
    private Scene creerEcranConnexion() {
        Label titre = new Label("Six qui prend - en ligne");
        titre.getStyleClass().add("titre-accueil");
        titre.getStyleClass().add("texte-table");

        TextField champAdresse = new TextField("localhost");     // valeur par défaut : le serveur sur ce PC
        TextField champPseudo = new TextField();
        champPseudo.setPromptText("Ton pseudo");

        champAdresse.setMaxWidth(300);
        champPseudo.setMaxWidth(300);

        statut = new Label("");
        statut.getStyleClass().add("texte-table");

        CheckBox caseTls = new CheckBox("Connexion sécurisée (TLS)");
        caseTls.getStyleClass().add("texte-table");
        champAdresse.setPromptText("adresse ou adresse:port");

        Button boutonConnecter = new Button("Se connecter");
        boutonConnecter.setOnAction(e -> seConnecter(champAdresse.getText(), caseTls.isSelected(), champPseudo.getText()));

        VBox racine = new VBox(15, titre, champAdresse, champPseudo, boutonConnecter, statut, caseTls);
        racine.setAlignment(Pos.CENTER);
        racine.getStyleClass().add("table");
        return creerScene(racine);
    }

    private void seConnecter(String saisie, boolean tls, String pseudo) {
        this.pseudo = pseudo;
        try {
            serveur = AdresseServeur.lire(saisie, tls);
        } catch (IllegalArgumentException e) {
            statut.setText("Adresse invalide : " + e.getMessage());
            return;
        }
        try {
            if (connexion == null) {
                connexion = new Connexion(serveur, message -> recevoir(message));
            }
            connexion.envoyer("NOM " + pseudo);
            statut.setText("Connexion...");
        } catch (SSLException ex) {
            statut.setText("Connexion sécurisée impossible : " + ex.getMessage());
        } catch (IOException ex) {
            statut.setText("Impossible de joindre " + serveur.hote() + ":" + serveur.port());
        }
    }

    // ===== LE CŒUR : chaque ligne reçue du serveur passe ici =====
    private void traiterMessage(String message) {
        etat.traiter(message);
        String commande = Protocole.commande(message);

        // une erreur hors partie (pseudo invalide, salon complet…) : dans le hall s'il est affiché, sinon sur l'écran de connexion
        if (plateau == null && commande.equals("ERREUR")) {
            if (hall != null) {
                hall.afficherMessage(etat.getDerniereErreur());
            } else {
                statut.setText(etat.getDerniereErreur());
            }
            return;
        }

        if (plateau != null && deconnecte && commande.equals("ERREUR")) {
            info.setText(etat.getDerniereErreur());
        }

        if (plateau == null && commande.equals("MAIN")) {
            creerEcranJeu();
        }

        if (commande.equals("POSE")) {
            int[] valeurs = Protocole.decoderValeurs(Protocole.donnees(message));
            poseurAAnimer = valeurs[0];
            valeurAAnimer = valeurs[1];
        } else if (commande.equals("RAMASSE")) {
            int[] valeurs = Protocole.decoderValeurs(Protocole.donnees(message));
            ramasseur = valeurs[0];
            gain = valeurs[1];
        }

        if (commande.equals("DECONNECTE")) {
            deconnecte = true;
            etat.aChoisiUneSerie();
            if (plateau == null) {
                connexion = null;
                hall = null;
                fenetre.setScene(creerEcranConnexion());
                statut.setText("Connexion perdue avec le serveur");
                return;
            }
            if (etat.getJeton() != null) {
                demarrerReconnexion();
            }
        }

        if (commande.equals("FIN_MANCHE")) {
            mancheACommencer = true;
        }
        
        if (commande.equals("A_TOI_DE_JOUER")) {
            if (mancheACommencer) {
                numeroManche++;
                numeroTour = 0;
                historique.ajouterNouvelleManche(numeroManche);
                mancheACommencer = false;
            }
            numeroTour++;
            historique.ajouterNouveauTour(numeroTour);
            historiqueVue.rafraichir();
        }
        
        if (commande.equals("BIENVENUE")) {
            deconnecte = false;
        }

        if (commande.equals("HALL")) {
            afficherHall();
            return;
        }
        if (commande.equals("SALONS")) {
            if (hall != null) {
                hall.afficher(etat.getSalons());              // la liste décodée par EtatClient
            }
            return;
        }
        if (commande.equals("BIENVENUE") && plateau == null && hall != null) {
            hall.afficherMessage("Salon " + etat.getNumeroSalon() + " : en attente des autres joueurs...");
        }

        if (commande.equals("CODE") && plateau == null && hall != null) {
            hall.afficherMessage("Salon " + etat.getNumeroSalon() + " (privé) : en attente des autres joueurs... Code à donner : " + etat.getCode());

        }

        if (plateau != null) {
            boolean finEtape = commande.equals("SCORES") && valeurAAnimer != -1;
            
            if (finEtape) {
                plateau.rafraichir(new Carte(valeurAAnimer));
                noterEtape();
            } else {
                plateau.rafraichir();
            }
            mainVue.rafraichir();
            scores.rafraichir();

            if (finEtape && ramasseur != -1) {
                scores.afficherGain(ramasseur, gain);
            }
            mettreAJourInfo();

            if (finEtape) {
                int duree = 400;
                if (ramasseur != -1) {
                    duree = 1300;
                }
                valeurAAnimer = -1;     // l'étape est finie : on oublie
                ramasseur = -1;
                mettreEnPause(duree);
            }

            if (commande.equals("FIN_PARTIE")) {
                fin = new FinPartieVue(etat, etat.getClassement(),
                () -> {
                    connexion.envoyer("REJOUER");
                    info.setText("En attente des autres joueurs...");
                }, 
                () -> connexion.envoyer("QUITTER"));
                racineJeu.getChildren().add(fin);
            }

            if (commande.equals("NOUVELLE_PARTIE")) {
                racineJeu.getChildren().remove(fin);
                fin = null;
                historique.vider();
                numeroManche = 0;
                numeroTour = 0;
                mancheACommencer = true;
                historiqueVue.rafraichir();
            }

            if (commande.equals("CHAT") && historique != null) {
                String donnees = Protocole.donnees(message);
                int position = Integer.parseInt(Protocole.commande(donnees));
                String texte = Protocole.donnees(donnees);
                historique.ajouterMessage(etat.getNom(position), texte);
                historiqueVue.rafraichir();
            }

            if (commande.equals("DELAI")) {
                chrono.setText("⏱ " + secondesRestantes() + " s");
                decompte.playFromStart();
            }
            if (commande.equals("POSE") || commande.equals("FIN_PARTIE") || commande.equals("DECONNECTE")) {
                decompte.stop();                              // l'attente est finie
                chrono.setText("");
            }
        }
    }

    // ===== ÉCRAN 2 : la partie =====
    private void creerEcranJeu() {
        info = new Label("La partie commence !");
        info.getStyleClass().add("texte-table");
        historique = new Historique();
        historiqueVue = new HistoriqueVue(historique);
        chrono = new Label("");
        chrono.getStyleClass().add("texte-table");

        scores = new ScoresVue(etat);
        plateau = new PlateauVue(etat, numeroSerie -> { 
            if (deconnecte || !etat.doisChoisirSerie()) {
                return;
            }
            connexion.envoyer("SERIE " + numeroSerie);
            etat.aChoisiUneSerie();
            mettreAJourInfo();
        });
        plateau.setPadding(new Insets(20));

        plateau.setOnDragOver(e -> {
            if (mainVue.getChildren().contains(e.getGestureSource())) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });

        plateau.setOnDragDropped(e -> {
            int numero = Integer.parseInt(e.getDragboard().getString());
            jouerCarte(numero);
            e.setDropCompleted(true);
            e.consume();
        });

        decompte = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            int restantes = secondesRestantes();
            if (restantes <= 0) {
                decompte.stop();
                chrono.setText("");
            } else {
                chrono.setText("⏱ " + restantes + " s");
            }
        }));
        decompte.setCycleCount(Timeline.INDEFINITE);

        mainVue = new MainVue(etat, numero -> jouerCarte(numero));

        TextField champChat = new TextField();
        champChat.setPromptText("Écris un message... ");
        Button boutonEnvoyer = new Button("Envoyer");

        Button boutonQuitter = new Button("Quitter le salon");
        boutonQuitter.setOnAction(e -> {
            if (!deconnecte) {
                connexion.envoyer("QUITTER");
            }
        });

        champChat.setOnAction(e-> envoyerChat(champChat));
        boutonEnvoyer.setOnAction(e -> envoyerChat(champChat));

        HBox ligneChat = new HBox(5, champChat, boutonEnvoyer, boutonQuitter);

        BorderPane ecran = new BorderPane();
        ecran.setPadding(new Insets(15));
        ecran.setCenter(plateau);
        ecran.setBottom(mainVue);
        ecran.setRight(new VBox(15, scores, historiqueVue, ligneChat));

        ecran.getStyleClass().add("table");

        racineJeu = new StackPane(ecran);
        fenetre.setScene(creerScene(racineJeu));

        HBox haut = new HBox(20, info, chrono);
        if (etat.getCode() != null) {
            Label labelCode = new Label("Code : " + etat.getCode());
            labelCode.getStyleClass().add("texte-table");
            Button boutonCopier = new Button("Copier");
            boutonCopier.setOnAction(e -> {
                ClipboardContent contenu = new ClipboardContent();
                contenu.putString(etat.getCode());
                Clipboard.getSystemClipboard().setContent(contenu);
                boutonCopier.setText("Copié !");
            });
            haut.getChildren().addAll(labelCode, boutonCopier);
        }
        ecran.setTop(haut);
    }

    private Scene creerScene(Parent racine) {
        Scene scene = new Scene(racine, 900, 620);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        return scene;
    }

    private void mettreAJourInfo() {
        if (deconnecte == true) {
            mainVue.setDisable(true);
            return;
        }
        if (etat.getClassement() != null) {
            info.setText("Partie terminée !");
        } else if (etat.doisChoisirSerie()) {
            info.setText("Ta carte est trop petite : clique sur la série à ramasser");
        } else if (etat.getQuiChoisit() != -1) {
            info.setText(etat.getNom(etat.getQuiChoisit()) + " choisit la série à ramasser...");
        } else if (etat.estMonTour()) {
            info.setText("À toi de jouer : choisis une carte");
        } else {
            info.setText("En attente des autres joueurs...");
        }

        mainVue.setDisable(!etat.estMonTour());
    }

    private void recevoir(String message) {
        if (Protocole.commande(message).equals("DELAI")) {
            int secondes = Integer.parseInt(Protocole.donnees(message));
            finDuDelai = System.currentTimeMillis() + secondes * 1000L;
        }
        file.add(message);
        traiterFile();
    }

    private int secondesRestantes() {
        long millisRestantes = finDuDelai - System.currentTimeMillis();
        return (int) Math.ceil(millisRestantes / 1000.0);
    }

    private void traiterFile() {
        while(!enPause && !file.isEmpty()) {
            traiterMessage(file.pollFirst());
        }
    }

    private void mettreEnPause(int millis) {
        enPause = true;
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(e -> {
            enPause = false;
            traiterFile();
        });
        pause.play();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void noterEtape() {
        historique.ajouterPose(etat.getNom(poseurAAnimer), valeurAAnimer);
        if (ramasseur != -1) {
            historique.ajouterRamassage(etat.getNom(ramasseur), gain);
            sons.jouerRamassage();
        } else {
            sons.jouerPose();
        }
        historiqueVue.rafraichir();
    }

    private void jouerCarte(int numero) {
        if (!etat.estMonTour()) {
            return;
        }
        Carte choisie = etat.getMaMain().getCarte(numero);
        connexion.envoyer("CARTE " + choisie.getValeur());
        etat.aJoueUneCarte();
        mettreAJourInfo();
    }

    private void envoyerChat(TextField champ) {
        String texte = champ.getText();
        if (deconnecte || texte.isBlank()) {
            return;
        }
        connexion.envoyer("CHAT " + texte);
        champ.clear();
    }

    private void demarrerReconnexion() {
        finReconnexion = System.currentTimeMillis() + Salon.DELAI_RETOUR * 1000L;                      // maintenant + la durée de la réservation du serveur
        info.setText("Connexion perdue : reconnexion en cours...");
        reconnexion = new Timeline(new KeyFrame(Duration.seconds(INTERVALLE_RECONNEXION), e -> tenterReconnexion()));
        reconnexion.setCycleCount(Timeline.INDEFINITE);
        reconnexion.play();
    }

    private void tenterReconnexion() {
        if (System.currentTimeMillis() > finReconnexion) {                                 // la réservation a expiré : inutile d'insister
            reconnexion.stop();
            info.setText("Connexion perdue définitivement");
            return;
        }
        try {
            connexion = new Connexion(serveur, message -> recevoir(message));
            connexion.envoyer("RETOUR " + etat.getJeton());
            reconnexion.stop();                    // connecté : on attend la réponse du serveur
        } catch (IOException ex) {
            // le serveur ne répond pas : on réessaiera au prochain tick
        }
    }

    private void afficherHall() {
        if (plateau != null) {
            quitterEcranJeu();
        }
        hall = new HallVue(pseudo, 
            arguments -> connexion.envoyer("REJOINDRE " + arguments),
            commande -> connexion.envoyer(commande));
        fenetre.setTitle("Six qui prend - en ligne");
        fenetre.setScene(creerScene(hall));
    }

    private void quitterEcranJeu() {
        if (decompte != null) {
            decompte.stop();                 // sinon le chrono continuerait de tourner dans le vide
        }
        plateau = null;
        mainVue = null;
        scores = null;
        racineJeu = null;
        fin = null;
        historique = null;
        historiqueVue = null;
        numeroManche = 0;
        numeroTour = 0;
        mancheACommencer = true;
        valeurAAnimer = -1;
        ramasseur = -1;
        poseurAAnimer = -1;
        deconnecte = false;
    }
}