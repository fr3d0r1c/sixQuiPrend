package reseau;

public interface Canal {
    void envoyer(String message);
    void fermer();
    String adresse();
}
