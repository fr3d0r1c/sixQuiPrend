package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.Pile;
import modele.Carte;

class TestPile {

	@Test
	void testConstructeur1() {
		Pile p = new Pile();
		p.ajouterCarte(new Carte(10));
		p.ajouterCarte(new Carte(11));
		p.ajouterCarte(new Carte(12));
		assertEquals(9, p.calculPoints(), "test du calcul des points dans la pile");
	}

	@Test
	void testConstructeur2() {
		Pile p = new Pile();
		p.ajouterCarte(new Carte(10));
		p.ajouterCarte(new Carte(11));
		p.ajouterCarte(new Carte(12));
		p.vider();
		assertEquals(0, p.calculPoints(), "test pour vider la pile");
	}

	@Test
	void testConstructeur3() {
		Pile p = new Pile();
		p.ajouterCarte(new Carte(10));
		p.ajouterCarte(new Carte(11));
		p.ajouterCarte(new Carte(12));
		assertEquals("{(10,3),(11,5),(12,1)}", p.toString(), "test de la m�thode\"toString\"");
	}

	@Test
	void testNombreDeCartes() {
		// PRÉPARER
		Pile pile = new Pile();

		assertEquals(0, pile.nombreDeCartes(), "une pile neuve ne contient aucune carte");

		pile.ajouterCarte(new Carte(55));
		pile.ajouterCarte(new Carte(10));

		assertEquals(2, pile.nombreDeCartes(), "la pile contient 2 cartes (et non 10 têtes)");

	}
}
