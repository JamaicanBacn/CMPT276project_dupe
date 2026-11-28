package game.entity;

import game.map.Direction;
import game.map.GameWorld;
import game.map.MapStructure;
import game.map.Position;
import game.ui.Sprites;

import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * A moving human enforcer that chases the robot one cell per tick.
 * Enemies cannot pass through walls or barriers, and sharing the
 * robot's cell costs a heart.
 *
 * @author Connor Nguyen
 */
public class MovingEnemy extends Entity {

    /** The type of this enemy. */
    private final EnemyType type;

    /** Used by enemy_3 to choose random steps. */
    private final Random random = new Random();

    /** True once this enemy has caught the player. */
    private boolean caught;

    /**
     * Creates a moving enemy of the given type.
     *
     * @param position starting grid location
     * @param type     enemy type
     */
    public MovingEnemy(Position position, EnemyType type) {
        super(position);
        this.type = type;
        this.caught = false;
    }

    /**
     * Returns the enemy type.
     *
     * @return the type of this enemy
     */
    public EnemyType getType() {
        return type;
    }

    /**
     * Tells whether this enemy moves on the given tick.
     * enemy_1 moves every ninth tick, the others every fourth tick,
     * making them roughly another 30% slower.
     *
     * @param tick the current game tick
     * @return true if the enemy should move this tick
     */
    public boolean shouldMove(long tick) {
        if (type == EnemyType.ENEMY_1) {
            return tick % 9 == 0;
        }
        return tick % 4 == 0;
    }

    /**
     * Records that this enemy has caught the player.
     */
    public void gameEnd() {
        caught = true;
    }

    /**
     * Tells whether this enemy has caught the player.
     *
     * @return true if the game ended because of this enemy
     */
    public boolean isCaught() {
        return caught;
    }

    /**
     * Checks whether this enemy currently shares the given cell.
     *
     * @param target the position to compare with
     * @return true if both are on the same cell
     */
    public boolean hasCaught(Position target) {
        return active && position.equals(target);
    }

    /**
     * Moves this enemy one cell toward the target if possible.
     *
     * @param target the cell to chase, usually the robot
     * @param world  the game world used for collision checks
     */
    public void moveTowards(Position target, GameWorld world) {
        setPosition(nextStep(target, world));
    }

    /**
     * Computes the next cell for this enemy.
     *
     * @param target the cell to chase
     * @param world  the game world used for collision checks
     * @return the cell the enemy should move to this tick
     */
    public Position nextStep(Position target, GameWorld world) {
        if (type == EnemyType.ENEMY_3) {
            return randomStep(world);
        }

        int rowStep = Integer.compare(target.row(), position.row());
        int colStep = Integer.compare(target.col(), position.col());

        Position vertical = new Position(position.row() + rowStep, position.col());
        Position horizontal = new Position(position.row(), position.col() + colStep);

        if (rowStep != 0 && !world.isBlocked(vertical)) {
            return vertical;
        }
        if (colStep != 0 && !world.isBlocked(horizontal)) {
            return horizontal;
        }
        return position;
    }

    /**
     * Picks a random walkable neighbour.
     *
     * @param world the game world used for collision checks
     * @return a random free neighbour, or the current cell
     */
    private Position randomStep(GameWorld world) {
        Position[] options = new Position[Direction.values().length];
        int count = 0;

        for (Direction direction : Direction.values()) {
            Position candidate = world.step(position, direction);
            if (!world.isBlocked(candidate)) {
                options[count++] = candidate;
            }
        }

        if (count == 0) {
            return position;
        }
        return options[random.nextInt(count)];
    }

    /**
     * Draws the enemy sprite with a coloured marker for its type.
     *
     * @param gc the JavaFX graphics context used to draw the enemy
     */
    @Override
    public void draw(GraphicsContext gc) {
        int tileSize = MapStructure.TILE_SIZE;
        double x = position.col() * tileSize;
        double y = position.row() * tileSize;

        if (image == null) {
            image = new Image(Sprites.ENEMY.getPath());
        }

        if (image != null) {
            gc.drawImage(image, x, y, tileSize, tileSize);
        }

        gc.setFill(typeColor());
        gc.fillRect(x, y + tileSize - 4, tileSize, 4);
    }

    /**
     * Returns the colour used to mark this enemy's type.
     *
     * @return the type colour
     */
    private Color typeColor() {
        switch (type) {
            case ENEMY_1:
                return Color.web("#ff4d4d");
            case ENEMY_2:
                return Color.web("#ffb000");
            default:
                return Color.web("#c64dff");
        }
    }
}
