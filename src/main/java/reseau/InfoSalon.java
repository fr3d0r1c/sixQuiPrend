package reseau;

import modele.TypeBot;

public record InfoSalon(int id, int places, int humains, int bots, TypeBot niveau, int seuil, boolean variante, boolean prive) {
    @Override
    public String toString() {
        return "Salon " + id + " : " + places + "/" + humains + " joueurs, " + bots + " bots, Niveau : " + niveau + ", seuil " + seuil + ", variante : " + (variante ? "oui" : "non") + (prive ? " · privé" : "");
    }
}