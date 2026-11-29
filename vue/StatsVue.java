package vue;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import modele.Statistiques;
import modele.TypeBot;
import javafx.geometry.Pos;

public class StatsVue extends VBox {
    private final Statistiques stats;

    public StatsVue(Statistiques stats) {
        super(4);
        setAlignment(Pos.CENTER);
        this.stats = stats;
        rafraichir();
    }

    public void rafraichir() {
        getChildren().clear();
        if (stats.nbParties(null) == 0) {
            ajouterTexte("Aucune partie jouée pour l'instant");
            return;
        }
        ajouterLigne("Toutes les parties", null);
        for (TypeBot niveau : TypeBot.values()) {
            if (stats.nbParties(niveau) > 0) {
                ajouterLigne("Contre " + niveau, niveau);
            }
        }
    }

    private void ajouterLigne(String titre, TypeBot niveau) {
        int parties = stats.nbParties(niveau);
        int victoires = stats.nbVictoires(niveau);
        int pourcentage = victoires * 100 / parties;
        String moyenne = String.format("%.1f", stats.scoreMoyen(niveau));
        ajouterTexte(titre + " : " + pluriel(parties, "partie") + ", " + victoires + " victoires (" + pourcentage
                + " %), meilleur score " + stats.meilleurScore(niveau) + ", moyenne " + moyenne);
    }

    private void ajouterTexte(String texte) {
        Label label = new Label(texte);
        label.getStyleClass().add("texte-table");
        getChildren().add(label);
    }

    private String pluriel(int n, String mot) {
        return n + " " + mot + (n > 1 ? "s" : "");
    }
}
