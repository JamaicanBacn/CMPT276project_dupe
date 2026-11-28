package game.map;

import javafx.scene.image.Image;
import game.ui.Sprites;

/**
 * Represents a wall on the game map.
 * A wall blocks the movement of the player and enemies.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public class Wall extends MapStructure {

    /** True if this wall is part of the outer border of the board */
    private final boolean boundary;

    /**
     * Creates a wall at the given position
     *
     * @param position grid location of the wall
     * @param boundary true if part of the outer border, false for internal maze walls
     * @param sprite The sprite representing the wall's appearance
     */

    public Wall(Position position, boolean boundary , Sprites sprite) {
        super(position);
        this.boundary = boundary;
        this.image = new Image(sprite.getPath());
    }

    /**
     * Returns whether this wall is part of the outer border.
     *
     * @return true for border walls, false for internal maze walls
     */
    public boolean isBoundary() {
        return boundary;
    }

    /**
     * Checks whether this wall blocks movement.
     *
     * @return true because a wall always blocks movement
     */
    @Override
    public boolean isBlocking() {
        return true;
    }
    
}
