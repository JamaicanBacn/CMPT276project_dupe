package game.entity;

import game.map.Position;
import game.ui.Sprites;
import javafx.scene.image.Image;

/**
 * A static punishment, the Virus, hidden on the board. Stepping on it
 * drains upgrade points from the player.
 *
 * @author Connor Nguyen
 */
public class StaticEnemy extends Entity implements isInteractable {

    /** Points removed from the player when this virus is triggered */
    private int deductPoint;

    /**
     * Creates a static enemy at the given position
     *
     * @param position    grid location
     * @param deductPoint points deducted when the player steps on it
     */
    public StaticEnemy(Position position, int deductPoint) {
        super(position);
        this.deductPoint = deductPoint;
        this.image = new Image(Sprites.VIRUS.getPath());
    }

    /**
     * Returns how many points this virus deducts
     *
     * @return the point deduction
     */
    public int getDeductPoint() {
        return deductPoint;
    }

    /**
     * Lowers the deduction applied by this virus
     *
     * @param amount points to remove from the deduction
     */
    public void reducePoint(int amount) {
        deductPoint = Math.max(0, deductPoint - amount);
    }

    /**
     * Triggers the deduction when the player steps on the virus
     */
    @Override
    public void interact() {
        delete();
    }

    /**
     * A virus collides while it is still active
     *
     * @return true if the virus has not been removed
     */
    @Override
    public boolean isCollide() {
        return active;
    }
}
