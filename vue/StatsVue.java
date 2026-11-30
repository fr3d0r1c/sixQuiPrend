package vue;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import modele.OptionsPartie;
import modele.Statistiques;
import modele.TypeBot;
import javafx.geometry.Pos;

public class StatsVue extends VBox {
    private final Statistiques stats;
    private int seuil = OptionsPartie.SEUIL_DEFAUT;
    private boolean variante = false;

    public StatsVue(Statistiques stats) {
        super(4);
        setAlignment(Pos.CENTER);
        this.stats = stats;
        rafraichir();
    }

    public void changerRegles(int seuil, boolean variante) {
        this.seuil = seuil;
        this.variante = variante;
        rafraichir();
    }

    public void rafraichir() {
        getChildren().clear();
        Statistiques filtrees = stats.pourRegles(seuil, variante);

        ajouterTexte("Statistiques : seuil " + seuil + ", " + (variante ? "avec variante" : "sans variante"));
        if (filtrees.nbParties(null) == 0) {
            ajouterTexte("Aucune partie jouée avec ces variantes");
            return;
        }
        ajouterLigne(filtrees, "Toutes les parties", null);
        for (TypeBot niveau : TypeBot.values()) {
            if (filtrees.nbParties(niveau) > 0) {
                ajouterLigne(filtrees, "Contre " + niveau, niveau);
            }
        }
    }

    private void ajouterLigne(Statistiques s, String titre, TypeBot niveau) {
        int parties = s.nbParties(niveau);
        int victoires = s.nbVictoires(niveau);
        int pourcentage = victoires * 100 / parties;
        String moyenne = String.format("%.1f", s.scoreMoyen(niveau));
        ajouterTexte(titre + " : " + pluriel(parties, "partie") + ", " + pluriel(victoires, "victoire") +  " (" + pourcentage
                + " %), meilleur score " + s.meilleurScore(niveau) + ", moyenne " + moyenne);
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
