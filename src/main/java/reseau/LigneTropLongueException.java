package reseau;

import java.io.IOException;

public class LigneTropLongueException extends IOException {
    public LigneTropLongueException(int limite) {
        super("Ligne trop longue (plus de " + limite + " octets)");
    }
}
