package vue;

import javafx.scene.control.ListView;
import modele.Historique;

public class HistoriqueVue extends ListView<String> {
    private final Historique historique;

    public HistoriqueVue(Historique historique) {
        this.historique = historique;
        setPrefHeight(300);
        getStyleClass().add("historique");
    }

    public void rafraichir() {
        getItems().clear();
        for (int i = 0; i < historique.taille(); i++) {
            getItems().add(historique.getLigne(i));
        }
        if (!getItems().isEmpty()) {
            scrollTo(getItems().size() - 1);
        }
    }
}
