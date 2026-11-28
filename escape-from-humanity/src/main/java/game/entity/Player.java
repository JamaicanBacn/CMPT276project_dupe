package game.entity;

import game.map.Position;
import game.ui.Sprites;
import javafx.scene.image.Image;
import game.map.GameWorld;
import game.map.Direction;

/**
 * Represents the player in the game.
 * The player occupies one grid position and can move around the board.
 *
 * @author Sarah Zeng
 */
public class Player extends Entity {

    /**
     * Creates a player at the given position.
     *
     * @param position the initial grid location of the player
     */
    public Player(Position position) {
        super(position);
        this.image = new Image(Sprites.PLAYER.getPath());
    }

    /**
     * Attempts to move the player one tile in the given direction.
     * Movement is prevented if the destination is outside the world
     * or contains a blocking structure.
     *
     * @param direction the direction to move
     * @param world     the game world used to check movement
     * @return true if the player successfully moved, false otherwise
     */
    public boolean move(Direction direction, GameWorld world) {
        Position nextPosition = world.step(position, direction);

        if (world.isBlocked(nextPosition) ){
            return false;
        }

        setPosition(nextPosition);
        return true;
    }
}