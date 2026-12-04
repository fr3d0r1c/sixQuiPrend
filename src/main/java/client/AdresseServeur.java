package client;

public record AdresseServeur(String hote, int port, boolean tls) {
    public static final int PORT_DIRECT = 5555;
    public static final int PORT_TLS = 8443;

    // "homelab.xxx.ts.net" ou "homelab.xxx.ts.net:10000"
    public static AdresseServeur lire(String saisie, boolean tls) {
        String texte = saisie.trim();
        if (texte.isEmpty()) {
            throw new IllegalArgumentException("Adresse vide");
        }
        int deuxPoints = texte.lastIndexOf(':');
        if (deuxPoints == -1) {                                   // pas de port : celui par défaut
            return new AdresseServeur(texte, tls ? PORT_TLS : PORT_DIRECT, tls); // 5555 en clair, 8443 en TLS
        }
        String hote = texte.substring(0, deuxPoints);
        int port = Integer.parseInt(texte.substring(deuxPoints + 1));   // lance NumberFormatException si ce n'est pas un nombre
        if (port < 1 || port > 65535) {                            // un port valide va de 1 à 65535
            throw new IllegalArgumentException("Port invalide : " + port);
        }
        return new AdresseServeur(hote, port, tls);
    }
}
