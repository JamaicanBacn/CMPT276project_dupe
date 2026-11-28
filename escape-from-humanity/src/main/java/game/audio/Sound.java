package game.audio;

/**
 * Sound effects and the background loop used by the game.
 *
 * @author Connor Nguyen
 */
public enum Sound {

    UI_CLICK("/sounds/ui_click.mp3", 0.4),
    BLUEPRINT_PICKUP("/sounds/blueprint_pickup.mp3", 0.55),
    BLUEPRINT_COMPLETE("/sounds/blueprint_complete.mp3", 0.65),
    CORE_SPAWN("/sounds/core_spawn.mp3", 0.5),
    VIRUS_HIT("/sounds/virus_hit.mp3", 0.65),
    WIN("/sounds/win.mp3", 0.75),
    LOSE("/sounds/lose.mp3", 0.75),
    GAME_LOOP("/sounds/game_loop.mp3", 0.15);

    private final String path;
    private final double volume;

    /**
     * Creates a sound entry.
     *
     * @param path   classpath location of the audio file
     * @param volume playback volume between 0 and 1
     */
    Sound(String path, double volume) {
        this.path = path;
        this.volume = volume;
    }

    /**
     * Returns the classpath location.
     *
     * @return the resource path
     */
    public String getPath() {
        return path;
    }

    /**
     * Returns the playback volume.
     *
     * @return volume between 0 and 1
     */
    public double getVolume() {
        return volume;
    }
}
