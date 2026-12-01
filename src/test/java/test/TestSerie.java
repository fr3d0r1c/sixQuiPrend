package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.Serie;
import modele.Carte;

class TestSerie {

	@Test
	void testConstructeur1() {
		Serie s = new Serie();
		assertEquals(0, s.nombreDeCartes(), "test de la cr�ation d'une s�rie");
	}

	@Test
	void testConstructeur2() {
		Serie s = new Serie();
		s.ajouterCarte(new Carte(10));
		assertEquals(1, s.nombreDeCartes(), "test de l'ajout d'une carte");
	}

	@Test
	void testConstructeur3() {
		Serie s = new Serie();
		s.ajouterCarte(new Carte(10));
		s.ajouterCarte(new Carte(11));
		s.ajouterCarte(new Carte(12));
		assertEquals("[(10,3),(11,5),(12,1)]", s.toString(), 
				"test de l'affichage d'une s�rie");
	}

	@Test
	void testConstructeur4() {
		Serie s = new Serie();
		Carte c1 = new Carte(10);
		Carte c2 = new Carte(11);
		Carte c3 = new Carte(12);
		s.ajouterCarte(c1);
		s.ajouterCarte(c2);
		s.ajouterCarte(c3);
		assertSame(c1, s.getCarte(0), "test de la fonction getCarte");
		assertSame(c3, s.derniereCarte(), "test de la fonction derniereCarte");
	}

	@Test
	void testConstructeur5() {
		Serie s = new Serie();
		Carte c1 = new Carte(10);
		Carte c2 = new Carte(11);
		Carte c3 = new Carte(12);
		s.ajouterCarte(c1);
		s.ajouterCarte(c2);
		s.ajouterCarte(c3);
		s.vider();
		assertEquals(0, s.nombreDeCartes(), "test de la fonction vider");
	}
}
