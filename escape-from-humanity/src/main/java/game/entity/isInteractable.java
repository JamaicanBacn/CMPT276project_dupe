package game.entity;

/**
 * Anything the player can step on and interact with, such as rewards
 * and static punishments.
 *
 * @author Connor Nguyen
 */
public interface isInteractable {

    /**
     * Applies the effect of touching this object
     */
    void interact();

    /**
     * Checks whether the player currently collides with this object
     *
     * @return true if the object can be triggered
     */
    boolean isCollide();
}
