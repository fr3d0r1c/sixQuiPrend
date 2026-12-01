package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.Main;
import modele.Carte;

class TestMain {
	
	@Test
	void testConstructeur1() {
		Main m = new Main();
		assertEquals(0, m.nombreDeCartes(), "test de la cr�ation d'une main");
	}

	@Test
	void testConstructeur2() {
		Main m = new Main();
		m.ajouterCarte(new Carte(10));
		assertEquals(1, m.nombreDeCartes(), "test de l'ajout d'une carte");
	}

	@Test
	void testConstructeur3() {
		Main m = new Main();
		m.ajouterCarte(new Carte(10));
		m.ajouterCarte(new Carte(11));
		m.ajouterCarte(new Carte(12));
		assertEquals("[(10,3),(11,5),(12,1)]", m.toString(), 
				"test de l'affichage d'une main");
	}

	@Test
	void testConstructeur4() {
		Main m = new Main();
		Carte c1 = new Carte(10);
		m.ajouterCarte(c1);
		m.ajouterCarte(new Carte(11));
		m.ajouterCarte(new Carte(12));
		Carte c2 = m.prendreUneCarte(0);
		assertSame(c1, c2, "test pour prendre la premi�re carte de la main");
		assertEquals("[(11,5),(12,1)]", m.toString(), 
				"test du reste de la main apr�s avoir pris la premi�re carte de la main");
	}

	@Test
	void testConstructeur5() {
		Main m = new Main();
		Carte c1 = new Carte(11);
		m.ajouterCarte(new Carte(10));
		m.ajouterCarte(c1);
		m.ajouterCarte(new Carte(12));
		Carte c2 = m.prendreUneCarte(1);
		assertSame(c1, c2, "test pour prendre la deuxi�me carte de la main");
		assertEquals("[(10,3),(12,1)]", m.toString(), 
				"test du reste de la main apr�s avoir pris la deuxi�me carte de la main");
	}

	@Test
	void testConstructeur6() {
		Main m = new Main();
		Carte c1 = new Carte(12);
		m.ajouterCarte(new Carte(10));
		m.ajouterCarte(new Carte(11));
		m.ajouterCarte(c1);
		Carte c2 = m.prendreUneCarte(2);
		assertSame(c1, c2, "test pour prendre la troisi�me carte de la main");
		assertEquals("[(10,3),(11,5)]", m.toString(), 
				"test du reste de la main apr�s avoir pris la deuxi�me carte de la main");
	}

	@Test
	void testTrouverCarte() {
		Main main = new Main();
		main.ajouterCarte(new Carte(12));
		main.ajouterCarte(new Carte(45));
		main.ajouterCarte(new Carte(98));

		assertEquals(0, main.trouverCarte(12), "la 1re carte est trouvée en position 0");
		assertEquals(2, main.trouverCarte(98), "la dernière carte est trouvée aussi");
		assertEquals(-1, main.trouverCarte(50), "une carte absente renvoie -1");

	}
}