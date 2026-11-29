package vue;

import java.net.URL;
import javafx.scene.media.AudioClip;

public class Sons {
    private final AudioClip pose;
    private final AudioClip ramassage;
    private boolean actifs = true;

    public Sons() {
        pose = charger("/sons/pose.wav");
        ramassage = charger("/sons/ramassage.wav");
    }

    private AudioClip charger(String chemin) {
        URL url = getClass().getResource(chemin);
        if (url == null) {
            System.out.println("Son introuvable : " + chemin);
            return null;
        }
        return new AudioClip(url.toExternalForm());
    }

    public void jouerPose() {
        if (actifs && pose != null) {
            pose.play();
        }
    }

    public void jouerRamassage() {
        if (actifs && ramassage != null) {
            ramassage.play();
        }
    }

    public void setActifs(boolean actifs) { this.actifs = actifs; }
}
