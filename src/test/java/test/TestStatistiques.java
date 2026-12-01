package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import modele.OptionsPartie;
import modele.ResultatPartie;
import modele.Statistiques;
import modele.TypeBot;

class TestStatistiques {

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

    @Test
    void testToutesLesParties() {
        Statistiques stats = creerStats();

        assertEquals(4, stats.nbParties(null),         "4 parties au total");
        assertEquals(2, stats.nbVictoires(null),       "2 parties / 4");
        assertEquals(10, stats.meilleurScore(null),     "le meilleur score est le plus petit : 10");
        assertEquals(23.75, stats.scoreMoyen(null), 0.001,    "le score moyen de toutes les parties est 21");
    }

    @Test
    void testParNiveau() {
        Statistiques stats = creerStats();

        assertEquals(2, stats.nbParties(TypeBot.EXPERT),       "2 parties contre le bot expert");
        assertEquals(1, stats.nbVictoires(TypeBot.EXPERT),     "1 victoire contre le bot expert");
        assertEquals(20, stats.meilleurScore(TypeBot.EXPERT),   "le meilleur score contre l'EXPERT ne tient pas compte des parties contre MOYEN");
        assertEquals(30, stats.scoreMoyen(TypeBot.EXPERT), 0.001,  "Le score moyen contre l'EXPERT ne tine tpas en compte des parties contre MOYEN");
    }

    @Test
    void testAucunePartie() {
        // cas 1 : des statistiques complètement vides
        Statistiques vide = new Statistiques();
        assertEquals(0, vide.nbParties(null),          "aucune partie enregistrée");
        assertEquals(-1, vide.meilleurScore(null),      "sans partie, le meilleur score vaut -1");
        assertEquals(-1, vide.scoreMoyen(null), 0.001,     "sans partie, le score moyen vaut -1 (et pas de division par zéro)");

        // cas 2 : des parties, mais aucune contre ce niveau
        Statistiques stats = creerStats();
        assertEquals(0, stats.nbParties(TypeBot.FACILE),       "Aucune partie enregistrée contre le bot FACILE");
        assertEquals(-1, stats.meilleurScore(TypeBot.FACILE),   "sans partie : le meilleur socre vaut -1");
        assertEquals(-1, stats.scoreMoyen(TypeBot.FACILE), 0.001,  "sans partie, le score moyen vaut -1");
    }

    @Test
    void testFichierAbsent() throws IOException {
        Path fichier = Files.createTempFile("stats", ".txt");
        Files.delete(fichier);                     // on s'assure qu'il n'existe pas
        Statistiques stats = Statistiques.charger(fichier);
        assertEquals(0, stats.nbParties(null), "Il n'y a aucune parties dans le fichier");
    }

    @Test
    void testLigneFautiveIgnoree() throws IOException {
        Path fichier = Files.createTempFile("stats", ".txt");
        Files.write(fichier, List.of(
            "2026-11-29;EXPERT;3;40;non",
            "n'importe quoi",
            "2026-11-29;MOYEN;3;10;oui",
            "hier;EXPERT;3;42;non"));
        Statistiques stats = Statistiques.charger(fichier);
        assertEquals(2, stats.nbParties(null), "La ligne abimée est ignorée, les autres sont lues");
        Files.delete(fichier);
    }

    @Test
    void testEnregistrerPuisRecharger() throws IOException {
        Path fichier = Files.createTempFile("stats", ".txt");
        LocalDate jour = LocalDate.of(2026, 11, 29);
        
        Statistiques stats = new Statistiques();
        stats.enregistrer(new ResultatPartie(jour, TypeBot.EXPERT, 3, 40, false), fichier);
        stats.enregistrer(new ResultatPartie(jour, TypeBot.MOYEN, 3, 15, true), fichier);
        
        Statistiques relues = Statistiques.charger(fichier);
        assertEquals(2, relues.nbParties(null),      "les 2 parties enregistrées sont relues");
        assertEquals(15, relues.meilleurScore(null) ,  "le meilleur score est conservé à travers le fichier");
        assertEquals(1, relues.nbVictoires(null),    "la victoire est conservée à travers le fichier");
        Files.delete(fichier);
    }

    @Test
    void testPourRegles() {
        LocalDate jour = LocalDate.of(2026, 11, 29);
        Statistiques stats = new Statistiques();

        stats.ajouter(new ResultatPartie(jour, TypeBot.EXPERT, 3, 40, false));
        stats.ajouter(new ResultatPartie(jour, TypeBot.MOYEN, 3, 20, true));
        stats.ajouter(new ResultatPartie(jour, TypeBot.EXPERT, 1, 12, true, 30, true));

        assertEquals(2, stats.pourRegles(OptionsPartie.SEUIL_DEFAUT, false).nbParties(null),
            "2 parties aux règles officielles");
        assertEquals(1, stats.pourRegles(30, true).nbParties(null),
            "1 partie avec un seuil de 30 et la variante");

        // 2. les DEUX conditions doivent être vraies (le && est bien un « et »)
        assertEquals(0, stats.pourRegles(30, false).nbParties(null),
                "le seuil correspond mais pas la variante : aucune partie");

        // 3. les calculs fonctionnent sur les statistiques filtrées
        assertEquals(12, stats.pourRegles(30, true).meilleurScore(null),
                "le meilleur score avec ces règles ne tient pas compte des parties classiques");

        // 4. pourRegles crée un NOUVEL objet : l'original n'est pas modifié
        assertEquals(3, stats.nbParties(null),
                "les statistiques d'origine contiennent toujours les 3 parties");
    }
}
