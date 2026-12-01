package test;

import reseau.FiltreChat;

public class TestFiltreChat {
    public static void main(String[] args) {
        TestFiltreChat monTest = new TestFiltreChat();
        monTest.testMessageSansMotInterdit();
        monTest.testMotInterditMasque();
        monTest.testMajuscules();
        monTest.testScunthorpe();
        monTest.testPlusieursMots();
    }

    private void testMessageSansMotInterdit() {
        String texte = "bien joué à tous";
        Test.test(FiltreChat.censurer(texte).equals("bien joué à tous"), "un message sans mot interdit n'est pas modifié");
    }

    private void testMotInterditMasque() {
        Test.test(FiltreChat.censurer("t'es un idiot").equals("t'es un *****"),
                "le mot interdit est remplacé par autant d'étoiles que de lettres");
    }

    private void testMajuscules() {
        Test.test(FiltreChat.censurer("IDIOT").equals("*****"),
                "le mot interdit est masqué même en majuscules");
    }

    private void testScunthorpe() {
        String texte = "je suis content";
        Test.test(FiltreChat.censurer(texte).equals("je suis content"),
                "un mot qui contient un mot interdit n'est pas masqué");
    }

    private void testPlusieursMots() {
        Test.test(FiltreChat.censurer("idiot et con").equals("***** et ***"),
                "tous les mots interdits du message sont masqués, le reste est conservé");
    }
}
