package test;

import java.time.LocalDate;

import modele.ResultatPartie;
import modele.TypeBot;

public class TestResultatPartie {
    public static void main(String[] args) {
        TestResultatPartie monTest = new TestResultatPartie();
        monTest.testAllerRetour();
        monTest.testVersLigne();
        monTest.testLignesInvalides();
    }

    private void testAllerRetour() {
        ResultatPartie resultat = new ResultatPartie(LocalDate.of(2026, 11, 29), TypeBot.EXPERT, 3, 42, true);
        String ligne = resultat.versLigne();

        ResultatPartie result = ResultatPartie.depuisLigne(ligne);
        Test.test(result.getDate().equals(resultat.getDate()), "la date est conservée");
        Test.test(result.getNiveau() == resultat.getNiveau(), "le niveau est conservé");
        Test.test(result.getNbBots() == resultat.getNbBots(), "le nombre de bots est conservé");
        Test.test(result.getScore() == resultat.getScore(), "le score est conservé");
        Test.test(result.estVictoire() == resultat.estVictoire(), "La victoire est conservé");
    }

    private void testVersLigne() {
        ResultatPartie resultat = new ResultatPartie(LocalDate.of(2026, 11, 29), TypeBot.EXPERT, 3, 42, false);
        String ligne = resultat.versLigne();

        Test.test(ligne.equals("2026-11-29;EXPERT;3;42;non"), "le résultat est bien le meme");
    }

    private boolean estRefusee(String ligne) {
        try {
            ResultatPartie.depuisLigne(ligne);
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private void testLignesInvalides() {
        Test.test(estRefusee("2026-11-29;EXPERT;3;42"),            "une ligne avec un champ manquant est refusée");
        Test.test(estRefusee("2026-11-29;EXPERT;3;abc;non"),                                "un score qui n'est pas un nombre est refusé");
        Test.test(estRefusee("2026-11-29;SUPER;3;42;non"),                                "un niveau inconnu est refusé");
        Test.test(estRefusee("2026-11-29;EXPERT;3;42;peut-etre"),                                "une victoire autre que oui/non est refusée");
        Test.test(estRefusee("hier;EXPERT;3;42;non"),                                "une date invalide est refusée");
        Test.test(!estRefusee("2026-11-29;EXPERT;3;42;non"), "une ligne correcte est acceptée");
    }
}
