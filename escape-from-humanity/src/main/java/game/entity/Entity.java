package game.entity;

import game.map.Position;
import game.ui.Sprites;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Base class for everything that lives on the board and can be drawn.
 * An entity occupies one grid position and can be removed from play.
 *
 * @author Connor Nguyen
 */
public abstract class Entity {

    /** Grid location of this entity */
    protected Position position;

    /** True while this entity is still part of the game */
    protected boolean active;

    /** The image representing this entity */
    protected Image image;

    /** Size of one board cell in pixels. Must match the other entities. */
    public static final int TILE_SIZE = 32;

    /**
     * Creates an entity at the given position
     *
     * @param position grid location
     */
    protected Entity(Position position) {
        this.position = position;
        this.active = true;
    }

    /**
     * Returns the grid location
     *
     * @return the position of this entity
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Moves this entity to a new grid location
     *
     * @param position the new position
     */
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Tells whether this entity is still in play
     *
     * @return true if the entity has not been deleted
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Draws this entity on the game canvas.
     *
     * @param gc the graphics context used to draw the entity
     */
    public void draw(GraphicsContext gc) {
        gc.drawImage(
                image,
                position.col() * TILE_SIZE,
                position.row() * TILE_SIZE,
                TILE_SIZE,
                TILE_SIZE);
    }

    /**
     * Removes this entity from play
     */
    public void delete() {
        active = false;
    }

    /**
     * Changes the cell's image to the specified sprite.
     *
     * @param sprite the sprite to display
     */
    public void setSprite(Sprites sprite) {
        this.image = new Image(sprite.getPath());
    }

}
