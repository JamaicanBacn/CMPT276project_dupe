package game.map;

import game.entity.Entity;
import game.ui.Sprites;

/**
 * Base class for everything that makes up the static layout of the board
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public abstract class MapStructure extends Entity {
    /**
     * Creates a structure at the given position
     *
     * @param position grid location
     */
    protected MapStructure(Position position) {
        super(position);
    }

    /**
     * Creates a structure with its map sprite.
     *
     * @param position grid location
     * @param sprite the sprite representing the structure
     */
    protected MapStructure(Position position, Sprites sprite) {
        this(position);
        image = sprite.getImage();
    }

    /**
     * Tells whether this structure blocks movement into it
     *
     * @return true if player and enemies cannot enter
     */
    public abstract boolean isBlocking();
}
