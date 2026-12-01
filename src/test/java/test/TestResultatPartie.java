package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import modele.OptionsPartie;
import modele.ResultatPartie;
import modele.TypeBot;

class TestResultatPartie {

    @Test
    void testAllerRetour() {
        ResultatPartie resultat = new ResultatPartie(LocalDate.of(2026, 11, 29), TypeBot.EXPERT, 3, 42, true);
        String ligne = resultat.versLigne();

        ResultatPartie result = ResultatPartie.depuisLigne(ligne);
        assertEquals(resultat.getDate(), result.getDate(), "la date est conservée");
        assertSame(resultat.getNiveau(), result.getNiveau(), "le niveau est conservé");
        assertSame(resultat.getNbBots(), result.getNbBots(), "le nombre de bots est conservé");
        assertSame(resultat.getScore(), result.getScore(), "le score est conservé");
        assertSame(resultat.estVictoire(), result.estVictoire(), "La victoire est conservé");
    }

    @Test
    void testVersLigne() {
        ResultatPartie resultat = new ResultatPartie(LocalDate.of(2026, 11, 29), TypeBot.EXPERT, 3, 42, false);
        String ligne = resultat.versLigne();

        assertEquals("2026-11-29;EXPERT;3;42;non;66;non", ligne, "le résultat est bien le meme");
    }

    private boolean estRefusee(String ligne) {
        try {
            ResultatPartie.depuisLigne(ligne);
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }

    @Test
    void testLignesInvalides() {
        assertTrue(estRefusee("2026-11-29;EXPERT;3;42"),            "une ligne avec un champ manquant est refusée");
        assertTrue(estRefusee("2026-11-29;EXPERT;3;abc;non"),                                "un score qui n'est pas un nombre est refusé");
        assertTrue(estRefusee("2026-11-29;SUPER;3;42;non"),                                "un niveau inconnu est refusé");
        assertTrue(estRefusee("2026-11-29;EXPERT;3;42;peut-etre"),                                "une victoire autre que oui/non est refusée");
        assertTrue(estRefusee("hier;EXPERT;3;42;non"),                                "une date invalide est refusée");
        assertFalse(estRefusee("2026-11-29;EXPERT;3;42;non"), "une ligne correcte est acceptée");
        assertTrue(estRefusee("2026-11-29;EXPERT;3;42;non;30"), "Une ligne à 6 champs");
        assertTrue(estRefusee("2026-11-29;EXPERT;3;42;non;30;peu-etre"), "une ligne avec la variante autre que oui ou non");
    }

    @Test
    void testAllerRetourAvecRegles() {
        ResultatPartie resultat = new ResultatPartie(LocalDate.of(2026, 11, 29), TypeBot.EXPERT, 0, 15, true, 30, true);
        String ligne = resultat.versLigne();

        ResultatPartie result = ResultatPartie.depuisLigne(ligne);
        assertEquals(30, result.getSeuil(), "Le seuil est conservé");
        assertTrue(result.estVariante(), "la variante est conservée");
    }

    @Test
    void testAncienFormat() {
        ResultatPartie resultat = ResultatPartie.depuisLigne("2026-11-29;EXPERT;3;42;non");
        assertEquals(OptionsPartie.SEUIL_DEFAUT, resultat.getSeuil(), "le seuil par défaut est conservé");
        assertFalse(resultat.estVariante(), "Aucune variante conservé");
    }
}
