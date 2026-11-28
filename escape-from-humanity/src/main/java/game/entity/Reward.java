package game.entity;

import game.map.Position;
import game.ui.Sprites;
import javafx.scene.image.Image;

/**
 * A regular reward, the Blueprint, that awards upgrade points when
 * the player steps on it. Blueprints are removed once collected.
 *
 * @author Connor Nguyen
 */
public class Reward extends Entity implements isInteractable {

    /** Upgrade points granted by this reward */
    private int value;

    /** True once the player has picked this reward up */
    private boolean collected;

    /**
     * Creates a reward at the given position
     *
     * @param position grid location
     * @param value    upgrade points granted when collected
     */
    public Reward(Position position, int value) {
        super(position);
        this.value = value;
        this.collected = false;
        this.image = new Image(Sprites.BLUEPRINT.getPath());
    }

    /**
     * Returns how many points this reward is worth
     *
     * @return the reward value
     */
    public int getValue() {
        return value;
    }

    /**
     * Tells whether this reward has been collected
     *
     * @return true if collected, false otherwise
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Lowers the value of this reward. Used by penalties that reduce
     * the worth of a pending blueprint.
     *
     * @param amount points to remove
     */
    public void reducePoint(int amount) {
        value = Math.max(0, value - amount);
    }

    /**
     * Marks this reward as collected and removes it from the board
     */
    public void collect() {
        collected = true;
        delete();
    }

    /**
     * Collects the reward when the player steps on it
     */
    @Override
    public void interact() {
        collect();
    }

    /**
     * A reward collides while it is still on the board
     *
     * @return true if the reward has not been collected
     */
    @Override
    public boolean isCollide() {
        return !collected;
    }
}
