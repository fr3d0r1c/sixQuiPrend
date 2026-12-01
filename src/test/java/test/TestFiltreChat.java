package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import reseau.FiltreChat;

class TestFiltreChat {

    @Test 
    void testMessageSansMotInterdit() {
        String texte = "bien joué à tous";
        assertEquals("bien joué à tous", FiltreChat.censurer(texte), "un message sans mot interdit n'est pas modifié");
    }

    @Test
    void testMotInterditMasque() {
        assertEquals("t'es un *****", FiltreChat.censurer("t'es un idiot"),
                "le mot interdit est remplacé par autant d'étoiles que de lettres");
    }

    @Test
    void testMajuscules() {
        assertEquals("*****", FiltreChat.censurer("IDIOT"),
                "le mot interdit est masqué même en majuscules");
    }

    @Test
    void testScunthorpe() {
        String texte = "je suis content";
        assertEquals("je suis content", FiltreChat.censurer(texte),
                "un mot qui contient un mot interdit n'est pas masqué");
    }

    @Test 
    void testPlusieursMots() {
        assertEquals("***** et ***", FiltreChat.censurer("idiot et con"),
                "tous les mots interdits du message sont masqués, le reste est conservé");
    }
}
