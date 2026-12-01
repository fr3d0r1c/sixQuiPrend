package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import modele.Joueur;

class TestJoueur {

	@Test
	void testConstructeur1() {
		Joueur j = new Joueur("Arthur", false);
		assertEquals(0, j.getNom().compareTo("Arthur"), "test du nom");
		assertNotNull(j.getPile(), "test de la pile");
		assertNotNull(j.getMain(), "test de la main");
		assertFalse(j.estAvatar(), "test du champ \"avatar\"");
		assertEquals(0, j.getNombreDePoints(), "test du nombre initial de points");
	}

	@Test
	void testConstructeur2() {
		Joueur j = new Joueur("Joueur 1", true);
		assertTrue(j.estAvatar(), "test du champ \"avatar\"");
	}

	@Test
	void testConstructeur3() {
		Joueur j = new Joueur("Joueur 1", true);
		j.ajouterPoints(5);
		assertEquals(5, j.getNombreDePoints(), "test de l'ajout de points");
	}
}
