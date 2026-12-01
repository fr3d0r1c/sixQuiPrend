package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.Pioche;
import modele.Carte;

class TestPioche {
	
	/*@Test
	void testConstructeur1() {
		Pioche p = new Pioche();
		System.out.println(p);
	}*/

	@Test 
	void testConstructeur2() {
		Pioche p = new Pioche();
		boolean [] trouve = new boolean[105];
		for(int i=0; i<105; i++)
			trouve[i] = false;
		for(int i=0; i<104; i++)
			trouve[p.getCarte(i).getValeur()] = true;
		boolean result = true;
		int i=1;
		while(i<=104 && result)
			result&=trouve[i++];
		assertTrue(result, "test de la présence de toutes les cartes");
	}

	@Test
	void testConstructeur3() {
		Pioche p = new Pioche();
		assertEquals(104, p.nombreCartesDisponibles(), "test du nombre initial de cartes disponibles");
		assertTrue(p.estDisponible(0), "test de la disponibilité de la première carte de la pioche");
		assertFalse(p.estDisponible(-1) , "test du paramêtre de \"estDisponible\"");
		assertFalse(p.estDisponible(104), "test du paramêtre de \"estDisponible\"");
	}	

	@Test
	void testConstructeur4() {
		Pioche p = new Pioche();
		Carte c1 = p.getCarte(0);
		Carte c2 = p.getCarte(1);
		Carte c3 = p.piocher();
		Carte c4 = p.piocher();
		assertSame(c1, c3, "test de la pioche du premier élément");
		assertFalse(p.estDisponible(0), "test de la pioche du premier élément");
		assertTrue(c2==c4, "test de la pioche du deuxième élément");
		assertFalse(p.estDisponible(1), "test de la pioche du deuxième élément");
	}

	@Test
	void testConstructeur5() {
		Pioche p = new Pioche();
		for(int i=0; i<104; i++)
			p.piocher();
		assertNull(p.piocher(), "test de piocher toutes les cartes");		
	}

	@Test
	void testConstructeur6() {
		Pioche p = new Pioche();
		for(int i=0; i<104; i++)
			p.piocher();
		p.reinitialiser();
		assertTrue(p.piocher()==p.getCarte(0), "test de la réinitialisation de la pioche");	
	}
}
