
package game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.entity.Player;
import game.map.Direction;
import game.map.Position;
import game.map.GameWorld;
import javafx.scene.canvas.Canvas;

/**
 * Tests the movement functionality of the Game class.
 */
class GameTest {

    private Game game;
    private Player player;
    private GameWorld world;

    @BeforeEach
    void setUp() {
        JavaFxTestSupport.init();
        player = new Player(new Position(5, 5));
        game = new Game(player, new Canvas());
    }

    /**
     * Tests that moving the player returns false when the direction is null.
     */
    @Test
    void testMovePlayerWithNullDirection() {
        boolean result = game.movePlayer(null);

        assertFalse(result);
    }

    /**
     * Tests that moving the player returns false when the player is null.
     */
    @Test
    void testMovePlayerWithNullPlayer() {
        game = new Game(null, new Canvas());

        boolean result = game.movePlayer(Direction.NORTH);

        assertFalse(result);
    }
}
