package game.ui;

import javafx.scene.image.Image;

public enum Sprites {
    WALL_STRAIGHT_A("/images/wall_straight_a.png"),
    WALL_STRAIGHT_B("/images/wall_straight_b.png"),
    WALL_CORNER_A("/images/wall_corner_a.png"),
    WALL_CORNER_B("/images/wall_corner_b.png"),
    WALL_T_JUNCTION_A("/images/wall_t_junction_a.png"),
    WALL_T_JUNCTION_B("/images/wall_t_junction_b.png"),
    WALL_CROSSROAD("/images/wall_crossroad.png"),

    RACK_DAMAGED("/images/rack_damaged.png"),
    RACK_BROKEN("/images/rack_broken.png"),

    POWER_CORE("/images/Power_cores.png"),

    FLOOR_CRACKED("/images/floor_cracked.png"),
    FLOOR_GRIMY("/images/floor_grimy.png"),
    FLOOR_PLAIN("/images/floor_plain.png"),
    FLOOR_SCUFFED("/images/floor_scuffed.png"),

    EXIT("/images/exit.png"),

    VIRUS("/images/virus.png"),
    BLUEPRINT("/images/blueprint.png"),
    PLAYER("/images/player.png"),
    ENEMY("/images/enemy.png");

    private final String path;
    private Image image;

    Sprites(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

    /**
     * Loads this sprite once and shares the image across entities and maps.
     *
     * @return the image for this sprite
     */
    public synchronized Image getImage() {
        if (image == null) {
            image = new Image(path);
        }
        return image;
    }
}
