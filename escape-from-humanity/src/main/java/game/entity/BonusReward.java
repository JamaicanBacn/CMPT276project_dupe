package game.entity;

import game.map.Position;
import game.map.MapStructure;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;
import game.ui.Sprites;

/**
 * A bonus reward, the Power Core, that spawns randomly and awards
 * extra points in addition to its point value.
 *
 * @author Connor Nguyen
 */
public class BonusReward extends Reward {

    /** Ticks left before this power core disappears */
    private int ticksLeft;



    /**
     * Creates a bonus reward with a custom lifetime
     *
     * @param position      grid location
     * @param value         upgrade points granted when collected
     * @param lifespanTicks ticks before the core expires
     */
    public BonusReward(Position position, int value, int lifespanTicks) {
        super(position, value);
        this.ticksLeft = lifespanTicks;
        this.image = new Image(Sprites.POWER_CORE.getPath());
    }

    /**
     * Advances the lifetime by one tick and removes the core when it expires
     */
    public void tick() {
        if (!isActive() || ticksLeft <= 0) {
            return;
        }

        ticksLeft--;

        if (ticksLeft <= 0) {
            delete();
        }
    }

    /**
     * Tells whether this power core has expired
     *
     * @return true when no lifetime ticks remain
     */
    public boolean isExpired() {
        return ticksLeft <= 0;
    }

    /**
     * Returns the lifetime ticks left
     *
     * @return ticks before the core expires
     */
    public int getTicksLeft() {
        return ticksLeft;
    }

    /**
     * Draws the power core as an orange square, smaller than a blueprint
     *
     * @param gc the graphics context used to draw
     */
}
