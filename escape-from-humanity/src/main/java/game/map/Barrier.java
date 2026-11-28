package game.map;

import game.ui.Sprites;
import javafx.scene.image.Image;
/**
 * Represents a barrier (server rack) on the game map.
 * A barrier blocks the player's and enemy's movement.
 *
 * @author Bhuvanesh Hari Kosaraju
 */


public class Barrier extends MapStructure {

    /**
     * Creates a barrier at the given position
     *
     * @param position The position of the barrier on the map
     * @param sprite The sprite representing the barrier's appearance
     */


    public Barrier(Position position , Sprites sprite) {
        super(position);
        this.image = new Image(sprite.getPath());
    }

    /**
     * Checks whether this barrier blocks the movement
     *
     * @return true because a barrier blocks movement
     */
    @Override
    public boolean isBlocking() {
        return true;
    }

}