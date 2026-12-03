package reseau;

import modele.TypeBot;

public record InfoSalon(int id, int places, int humains, int bots, TypeBot niveau, int seuil, boolean variante) {}
