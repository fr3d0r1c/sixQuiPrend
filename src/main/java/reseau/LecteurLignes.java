package reseau;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class LecteurLignes {
    private final InputStream entree;
    private final int limite;

    public LecteurLignes(InputStream entree, int limite) {
        this.entree = new BufferedInputStream(entree);   // lire octet par octet sans tampon serait très lent
        this.limite = limite;
    }

    // renvoie la ligne suivante, ou null si la connexion est fermée
    public String lireLigne() throws IOException {
        ByteArrayOutputStream octets = new ByteArrayOutputStream();
        int octet;
        while ((octet = entree.read()) != -1) {         // read() renvoie -1 à la fin du flux
            if (octet == '\n') {
                return new String(octets.toByteArray(), StandardCharsets.UTF_8); // la ligne est complète : décoder les octets en UTF-8
            }
            if (octet != '\r') {                        // Windows termine les lignes par \r\n : on ignore le \r
                octets.write(octet);
                if (octets.size() > limite) {           // la limite est dépassée
                    throw new LigneTropLongueException(limite);
                }
            }
        }
        // fin du flux : s'il restait une ligne sans \n, on la renvoie ; sinon null
        return octets.size() == 0 ? null : new String(octets.toByteArray(), StandardCharsets.UTF_8);
    }
}