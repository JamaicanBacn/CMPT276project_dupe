package game.map;

import game.entity.Entity;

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
        image = null;
    }

    /**
     * Tells whether this structure blocks movement into it
     *
     * @return true if player and enemies cannot enter
     */
    public abstract boolean isBlocking();
}