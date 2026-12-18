package vue;

import java.util.List;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import modele.OptionsPartie;
import modele.TypeBot;
import reseau.InfoSalon;

public class HallVue extends VBox {
    private final ListView<InfoSalon> liste = new ListView<>();
    private final Label message = new Label("");

    public HallVue(String pseudo, Consumer<String> rejoindre, Consumer<String> creer) {
        message.getStyleClass().add("texte-table");
        Label titre = new Label("Bienvenue " + pseudo + " !");
        titre.getStyleClass().add("titre-accueil");
        titre.getStyleClass().add("texte-table");

        TextField champCode = new TextField();
        champCode.setPromptText("Code à 6 caractères");
        champCode.setVisible(false);
        champCode.setManaged(false);

        liste.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> {
            boolean prive = nouveau != null && nouveau.prive();
            champCode.setVisible(prive);
            champCode.setManaged(prive);
            champCode.clear();
        });

        Button boutonRejoindre = new Button("Rejoindre");
        boutonRejoindre.setOnAction(e -> {
            InfoSalon choisi = liste.getSelectionModel().getSelectedItem();
            if (choisi == null) {
                return;
            }
            if (choisi.prive()) {
                String code = champCode.getText().trim();
                if (code.length() != 6) {
                    afficherMessage("Le code fait 6 caractères");
                    return;
                }
                rejoindre.accept(choisi.id() + " " + code);
            } else {
                rejoindre.accept(String.valueOf(choisi.id()));
            }
        });

        Spinner<Integer> humains = new Spinner<>(1, 10, 2);     // min, max, valeur de départ
        Spinner<Integer> bots = new Spinner<>(0, 9, 1);
        ComboBox<TypeBot> niveau = new ComboBox<>();
        niveau.getItems().addAll(TypeBot.values());
        niveau.setValue(TypeBot.MOYEN);
        Spinner<Integer> spinnerSeuil = new Spinner<>(OptionsPartie.SEUIL_MIN, OptionsPartie.SEUIL_MAX, OptionsPartie.SEUIL_DEFAUT, 5);
        Spinner<Integer> spinnerDelaiCarte = new Spinner<>(OptionsPartie.DELAI_CARTE_MIN, OptionsPartie.DELAI_CARTE_MAX, OptionsPartie.DELAI_CARTE_DEFAUT, 5);
        Spinner<Integer> spinnerDelaiSerie = new Spinner<>(OptionsPartie.DELAI_SERIE_MIN, OptionsPartie.DELAI_SERIE_MAX, OptionsPartie.DELAI_SERIE_DEFAUT, 5);
        CheckBox caseVariante = new CheckBox("Variante tactique (moins de cartes)");
        CheckBox casePrive = new CheckBox("Salon privé");

        getStyleClass().add("texte-table");
        caseVariante.getStyleClass().add("texte-table");
        casePrive.getStyleClass().add("texte-table");

        Button boutonCreer = new Button("Créer un salon");
        boutonCreer.setOnAction(e -> {
            String commande = "CREER humains=" + humains.getValue() + " bots=" + bots.getValue() + " niveau=" + niveau.getValue() + " seuil=" + spinnerSeuil.getValue() + " variante=" + (caseVariante.isSelected() ? "oui" : "non") + " delaicarte=" + spinnerDelaiCarte.getValue() + " delaiserie=" + spinnerDelaiSerie.getValue() + " prive=" + (casePrive.isSelected() ? "oui" : "non");
            creer.accept(commande);
        });

        HBox ligneJoueurs = new HBox(10, etiquette("Humains"), humains, etiquette("Bots"), bots);
        HBox ligneRegles  = new HBox(10, etiquette("Niveau"), niveau, etiquette("Seuil"), spinnerSeuil,  etiquette("Délai Carte"), spinnerDelaiCarte, etiquette("Délai Série"), spinnerDelaiSerie, caseVariante, casePrive);

        this.getChildren().addAll(titre, liste, champCode, boutonRejoindre, ligneJoueurs, ligneRegles, boutonCreer, message);
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.getStyleClass().add("table");
    }

    public void afficher(List<InfoSalon> salons) {
        liste.getItems().setAll(salons);       // remplace TOUT le contenu
    }

    public void afficherMessage(String texte) {
        message.setText(texte);
    }

    private Label etiquette(String texte) {
        Label l = new Label(texte);
        l.getStyleClass().add("texte-table");
        return l;
    }
}
