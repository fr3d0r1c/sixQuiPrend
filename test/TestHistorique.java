package test;

import modele.*;

public class TestHistorique {
    public static void main(String[] args) {
        TestHistorique monTest = new TestHistorique();
        monTest.testAjouterPose();
        monTest.testRamassage();
        monTest.testTailleMax(); 
        monTest.testNouveauTour();
        monTest.testVider();
        monTest.testMessage();
    }

    private void testAjouterPose() {
        Historique historique = new Historique();

        historique.ajouterPose("Bot 1", 47);
        Test.test(historique.taille() == 1, "On retrouve 1 ligne dans l'historique");
        Test.test(historique.getLigne(0).equals("Bot 1 pose 47"), "On retrouve bien le bon format");
    }

    private void testRamassage() {
        Historique historique = new Historique();

        historique.ajouterRamassage("Moi", 5);
        Test.test(historique.getLigne(0).contains("Moi") && historique.getLigne(0).contains("5"), "La ligne contient moi et 5");
    }

    private void testTailleMax() {
        Historique historique = new Historique();

        for (int i = 1; i <= Historique.TAILLE_MAX + 10; i++) {
            historique.ajouterPose("Moi", i);
        }
        Test.test(historique.taille() == Historique.TAILLE_MAX, "On retrouve " + Historique.TAILLE_MAX +  " lignes de pose");

        historique.ajouterRamassage("Moi", 5);
        Test.test(historique.getLigne(0).equals("Moi pose 12"), "getLigne(0) n'est plus la pose du 1 : c'est celle de 12");
        Test.test(historique.getLigne(Historique.TAILLE_MAX - 1).equals("Moi ramasse 5 🐮"), "La dernière ligne est la ligne de ramassage");
    }

    private void testNouveauTour() {
        Historique historique = new Historique();

        historique.ajouterNouveauTour(3);

        Test.test(historique.taille() == 1, "On retrouve 1 seule ligne dans l'historique");
        Test.test(historique.getLigne(0).contains("Tour 3"), "La ligne contient Tour 3");
    }

    private void testVider() {
        Historique historique = new Historique();

        for (int i = 1; i <= Historique.TAILLE_MAX + 10; i++) {
            historique.ajouterPose("Moi", i);
        }
        Test.test(historique.taille() == Historique.TAILLE_MAX, "Avant vider(), On retrouve " + Historique.TAILLE_MAX +  " lignes de pose");

        historique.vider();
        Test.test(historique.taille() == 0, "Après vider, on retrouve plus de ligne");
    }

    private void testMessage() {
        Historique historique = new Historique();

        historique.ajouterMessage("alice", "bien joué !");

        Test.test(historique.taille() == 1, "un message ajoute une ligne");
        Test.test(historique.getLigne(0).contains("alice"), "la ligne contient le nom de l'auteur");
        Test.test(historique.getLigne(0).contains("bien joué !"), "la ligne contient le texte du message");
    }
}
