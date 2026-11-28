package game.audio;

import javafx.application.Platform;
import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Loads and plays the game's sound effects on the JavaFX thread.
 * Safe to call from background threads such as the collision checker.
 *
 * @author Connor Nguyen
 */
public final class AudioManager {

    /** Loaded sound effects. */
    private static final Map<Sound, AudioClip> CLIPS = new EnumMap<>(Sound.class);

    /** Background music loop. */
    private static AudioClip music;

    /** True while all audio is muted. */
    private static boolean muted;

    private AudioManager() {
    }

    /**
     * Plays a sound effect once.
     *
     * @param sound the sound to play
     */
    public static void play(Sound sound) {
        if (sound == null || muted) {
            return;
        }

        runOnFx(() -> {
            AudioClip clip = clip(sound);
            if (clip != null) {
                clip.play(sound.getVolume());
            }
        });
    }

    /**
     * Starts the background game loop.
     */
    public static void startMusic() {
        if (muted) {
            return;
        }

        runOnFx(() -> {
            if (music == null) {
                music = load(Sound.GAME_LOOP);
            }
            if (music != null) {
                music.setCycleCount(AudioClip.INDEFINITE);
                if (!music.isPlaying()) {
                    music.play(Sound.GAME_LOOP.getVolume());
                }
            }
        });
    }

    /**
     * Stops the background game loop.
     */
    public static void stopMusic() {
        runOnFx(() -> {
            if (music != null) {
                music.stop();
            }
        });
    }

    /**
     * Mutes or unmutes all audio. Muting also stops the music loop.
     *
     * @param value true to mute
     */
    public static void setMuted(boolean value) {
        muted = value;
        if (muted) {
            stopMusic();
        }
    }

    /**
     * Tells whether audio is muted.
     *
     * @return true if muted
     */
    public static boolean isMuted() {
        return muted;
    }

    /**
     * Returns the loaded clip for a sound, loading it if needed.
     *
     * @param sound the sound to look up
     * @return the clip, or null if it could not be loaded
     */
    private static AudioClip clip(Sound sound) {
        AudioClip clip = CLIPS.get(sound);

        if (clip == null) {
            clip = load(sound);
            if (clip != null) {
                CLIPS.put(sound, clip);
            }
        }

        return clip;
    }

    /**
     * Loads a sound from the classpath.
     *
     * @param sound the sound to load
     * @return the clip, or null if the resource is missing or unsupported
     */
    private static AudioClip load(Sound sound) {
        URL resource = Sound.class.getResource(sound.getPath());

        if (resource == null) {
            return null;
        }

        try {
            return new AudioClip(resource.toExternalForm());
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Runs an action on the JavaFX application thread.
     *
     * @param action the action to run
     */
    private static void runOnFx(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        try {
            Platform.runLater(action);
        } catch (IllegalStateException e) {
            // JavaFX toolkit is not running; ignore the sound request.
        }
    }
}
