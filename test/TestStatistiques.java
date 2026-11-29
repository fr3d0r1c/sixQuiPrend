package test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import modele.OptionsPartie;
import modele.ResultatPartie;
import modele.Statistiques;
import modele.TypeBot;

public class TestStatistiques {
    public static void main(String[] args) throws IOException {
        TestStatistiques monTest = new TestStatistiques();
        monTest.testToutesLesParties();
        monTest.testParNiveau();
        monTest.testAucunePartie();
        monTest.testFichierAbsent();
        monTest.testLigneFautiveIgnoree();
        monTest.testEnregistrerPuisRecharger();
        monTest.testPourRegles();
    }

    // les 4 parties de référence, utilisées par plusieurs tests
    private Statistiques creerStats() {
        Statistiques stats = new Statistiques();
        LocalDate jour = LocalDate.of(2026, 11, 29);
        stats.ajouter(new ResultatPartie(jour, TypeBot.EXPERT, 3, 40, false));
        stats.ajouter(new ResultatPartie(jour, TypeBot.EXPERT, 3, 20, true));
        stats.ajouter(new ResultatPartie(jour, TypeBot.MOYEN, 3, 10, true));
        stats.ajouter(new ResultatPartie(jour, TypeBot.MOYEN, 3, 25, false));
        return stats;
    }

    private boolean egal(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private void testToutesLesParties() {
        Statistiques stats = creerStats();

        Test.test(stats.nbParties(null) == 4,         "4 parties au total");
        Test.test(stats.nbVictoires(null) == 2,       "2 parties / 4");
        Test.test(stats.meilleurScore(null) == 10,     "le meilleur score est le plus petit : 10");
        Test.test(egal(stats.scoreMoyen(null), 23.75),    "le score moyen de toutes les parties est 21");
    }

    private void testParNiveau() {
        Statistiques stats = creerStats();

        Test.test(stats.nbParties(TypeBot.EXPERT) == 2,       "2 parties contre le bot expert");
        Test.test(stats.nbVictoires(TypeBot.EXPERT) == 1,     "1 victoire contre le bot expert");
        Test.test(stats.meilleurScore(TypeBot.EXPERT) == 20,   "le meilleur score contre l'EXPERT ne tient pas compte des parties contre MOYEN");
        Test.test(egal(stats.scoreMoyen(TypeBot.EXPERT), 30),  "Le score moyen contre l'EXPERT ne tine tpas en compte des parties contre MOYEN");
    }

    private void testAucunePartie() {
        // cas 1 : des statistiques complètement vides
        Statistiques vide = new Statistiques();
        Test.test(vide.nbParties(null) == 0,          "aucune partie enregistrée");
        Test.test(vide.meilleurScore(null) == -1,      "sans partie, le meilleur score vaut -1");
        Test.test(egal(vide.scoreMoyen(null), -1),     "sans partie, le score moyen vaut -1 (et pas de division par zéro)");

        // cas 2 : des parties, mais aucune contre ce niveau
        Statistiques stats = creerStats();
        Test.test(stats.nbParties(TypeBot.FACILE) == 0,       "Aucune partie enregistrée contre le bot FACILE");
        Test.test(stats.meilleurScore(TypeBot.FACILE) == -1,   "sans partie : le meilleur socre vaut -1");
        Test.test(egal(stats.scoreMoyen(TypeBot.FACILE), -1),  "sans partie, le score moyen vaut -1");
    }

    private void testFichierAbsent() throws IOException {
        Path fichier = Files.createTempFile("stats", ".txt");
        Files.delete(fichier);                     // on s'assure qu'il n'existe pas
        Statistiques stats = Statistiques.charger(fichier);
        Test.test(stats.nbParties(null) == 0, "Il n'y a aucune parties dans le fichier");
    }

    private void testLigneFautiveIgnoree() throws IOException {
        Path fichier = Files.createTempFile("stats", ".txt");
        Files.write(fichier, List.of(
            "2026-11-29;EXPERT;3;40;non",
            "n'importe quoi",
            "2026-11-29;MOYEN;3;10;oui",
            "hier;EXPERT;3;42;non"));
        Statistiques stats = Statistiques.charger(fichier);
        Test.test(stats.nbParties(null) == 2, "La ligne abimée est ignorée, les autres sont lues");
        Files.delete(fichier);
    }

    private void testEnregistrerPuisRecharger() throws IOException {
        Path fichier = Files.createTempFile("stats", ".txt");
        LocalDate jour = LocalDate.of(2026, 11, 29);
        
        Statistiques stats = new Statistiques();
        stats.enregistrer(new ResultatPartie(jour, TypeBot.EXPERT, 3, 40, false), fichier);
        stats.enregistrer(new ResultatPartie(jour, TypeBot.MOYEN, 3, 15, true), fichier);
        
        Statistiques relues = Statistiques.charger(fichier);
        Test.test(relues.nbParties(null) == 2,      "les 2 parties enregistrées sont relues");
        Test.test(relues.meilleurScore(null) == 15,  "le meilleur score est conservé à travers le fichier");
        Test.test(relues.nbVictoires(null) == 1,    "la victoire est conservée à travers le fichier");
        Files.delete(fichier);
    }

    private void testPourRegles() {
        LocalDate jour = LocalDate.of(2026, 11, 29);
        Statistiques stats = new Statistiques();

        stats.ajouter(new ResultatPartie(jour, TypeBot.EXPERT, 3, 40, false));
        stats.ajouter(new ResultatPartie(jour, TypeBot.MOYEN, 3, 20, true));
        stats.ajouter(new ResultatPartie(jour, TypeBot.EXPERT, 1, 12, true, 30, true));

        Test.test(stats.pourRegles(OptionsPartie.SEUIL_DEFAUT, false).nbParties(null) == 2,
            "2 parties aux règles officielles");
        Test.test(stats.pourRegles(30, true).nbParties(null) == 1,
            "1 partie avec un seuil de 30 et la variante");

        // 2. les DEUX conditions doivent être vraies (le && est bien un « et »)
        Test.test(stats.pourRegles(30, false).nbParties(null) == 0,
                "le seuil correspond mais pas la variante : aucune partie");

        // 3. les calculs fonctionnent sur les statistiques filtrées
        Test.test(stats.pourRegles(30, true).meilleurScore(null) == 12,
                "le meilleur score avec ces règles ne tient pas compte des parties classiques");

        // 4. pourRegles crée un NOUVEL objet : l'original n'est pas modifié
        Test.test(stats.nbParties(null) == 3,
                "les statistiques d'origine contiennent toujours les 3 parties");
    }
}
