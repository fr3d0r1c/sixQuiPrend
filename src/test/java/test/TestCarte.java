package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.Carte;

class TestCarte {

	@Test
	void testConstructeur1() {
		Carte c = new Carte(1);
		assertEquals(1, c.getValeur(), "test numéro de la carte 1");
		assertEquals(1, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf de la carte 1");
	}
	
	@Test
	void testConstructeur2() {
		Carte c = new Carte(104);
		assertEquals(104, c.getValeur(), "test numéro de la carte 104");
		assertEquals(1, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf de la carte 104");
	}

	@Test
	void testConstructeur3() {
		Carte c = new Carte(13);
		assertEquals(13, c.getValeur(), "test numéro de la carte 13");
		assertEquals(1, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf de la carte 13");
	}

	@Test
	void testConstructeur4() {
		Carte c = new Carte(0);
		assertEquals(0, c.getValeur(), "test numéro carte 0 (impossible)");
		assertEquals(0, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf carte 0 (impossible)");
	}

	@Test
	void testConstructeur5() {
		Carte c = new Carte(105);
		assertEquals(0, c.getValeur(), "test numéro carte 105 (impossible)");
		assertEquals(0, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf carte 105 (impossible)");
	}

	@Test
	void testConstructeur6() {
		Carte c = new Carte(90);
		assertEquals(90, c.getValeur(), "test numéro carte 90");
		assertEquals(3, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf carte 90");
	}

	@Test
	void testConstructeur7() {
		Carte c = new Carte(85);
		assertEquals(85, c.getValeur(), "test numéro carte 85");
		assertEquals(7, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf carte 85");
	}	

	@Test
	void testConstructeur8() {
		Carte c = new Carte(55);
		assertEquals(55, c.getValeur(), "test numéro carte 55");
		assertEquals(7, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf carte 55");
	}

	@Test
	void testConstructeur9() {
		Carte c = new Carte(11);
		assertEquals(11, c.getValeur(), "test numéro carte 11");
		assertEquals(5, c.getNombreTetesDeBoeuf(), "test nombre de têtes de boeuf carte 11");
	}

	@Test
	void testConstructeur10() {
		Carte c = new Carte(77);
		assertEquals(0, c.toString().compareTo("(77,5)"), "test de l'affichage de la carte 77");
	}
	
}