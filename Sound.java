import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.InputStream;

public class Sound {
    private Clip clip;
    private String soundPath;

    public Sound(String path) {
        this.soundPath = path;
        loadSound();
    }

    private void loadSound() {
        try {
            InputStream is = getClass().getResourceAsStream(soundPath);
            if (is == null) {
                return;
            }
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(is);
            clip = AudioSystem.getClip();
            clip.open(audioStream);
        } catch (Exception e) {
            clip = null;
        }
    }

    public void play() {
        if (clip == null) {
            return;
        }
        try {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception e) {
        }
    }

    public void loop() {
        if (clip == null) {
            return;
        }
        try {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
        }
    }

    public void stop() {
        if (clip == null) {
            return;
        }
        try {
            clip.stop();
        } catch (Exception e) {
        }
    }
}
