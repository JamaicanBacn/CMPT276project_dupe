package game;

import game.engine.GameController;
import game.entity.Player;
import game.map.Direction;
import game.map.GameWorld;
import game.map.MapGenerator;
import game.map.MapStructure;
import game.map.Position;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

/**
 * Tests keyboard-based player movement in the Main class.
 * Verifies that pressing the WASD keys moves the player
 * in the correct direction when no obstacles are present.
 */
public class MainMovementTest {

    private Main main;
    private Game game;
    private GameController controller;
    private GameWorld world;
    private Player player;
    private Canvas canvas;

    @BeforeEach
    void setUp() throws Exception {
        JavaFxTestSupport.init();

        CountDownLatch ready = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                main = new Main();
                world = MapGenerator.generate();
                player = new Player(world.getStart());

                canvas = new Canvas(
                        world.getCols() * MapStructure.TILE_SIZE,
                        world.getRows() * MapStructure.TILE_SIZE);

                game = new Game(player, canvas);
                game.setWorld(world);

                controller = game.getGameController();
                // Key handling needs a playing state, with synchronous movement on the map.
                controller.startGame();

            } finally {
                ready.countDown();
            }
        });

        assertTrue(ready.await(10, TimeUnit.SECONDS));
    }

    /**
     * Tests that the W and UP keys map to the NORTH direction.
     */
    // @Test
    // void testDirectionForNorth() {
    // assertEquals(Direction.NORTH, main.directionFor(KeyCode.W));
    // assertEquals(Direction.NORTH, main.directionFor(KeyCode.UP));
    // }

    /**
     * Tests that the S and DOWN keys map to the SOUTH direction.
     */
    @Test
    void testDirectionForSouth() {
        assertEquals(Direction.SOUTH, main.directionFor(KeyCode.S));
        assertEquals(Direction.SOUTH, main.directionFor(KeyCode.DOWN));
    }

    /**
     * Tests that the A and LEFT keys map to the WEST direction.
     */
    @Test
    void testDirectionForWest() {
        assertEquals(Direction.WEST, main.directionFor(KeyCode.A));
        assertEquals(Direction.WEST, main.directionFor(KeyCode.LEFT));
    }

    /**
     * Tests that the D and RIGHT keys map to the EAST direction.
     */
    @Test
    void testDirectionForEast() {
        assertEquals(Direction.EAST, main.directionFor(KeyCode.D));
        assertEquals(Direction.EAST, main.directionFor(KeyCode.RIGHT));
    }

    @Test
    void testDirectionForInvalidKey() {
        assertNull(main.directionFor(KeyCode.SPACE));
    }

    /**
     * Tests that pressing W moves the player north.
     */
    @Test
    void testHandleKeyPressWwithNoObstacle() {
        game.setPlayerPosition(new Position(12, 13));
        Position originalPosition = game.getPlayerPosition();

        KeyEvent event = new KeyEvent(
                KeyEvent.KEY_PRESSED,
                "w",
                "W",
                KeyCode.W,
                false, false, false, false);

        main.handleKeyPress(event, controller, game);

        assertEquals(
                new Position(
                        originalPosition.row() - 1,
                        originalPosition.col()),
                game.getPlayerPosition());
    }

    /**
     * Tests that pressing A moves the player west.
     */
    @Test
    void testHandleKeyPressAwithNoObstacle() {
        game.setPlayerPosition(new Position(12, 13));
        Position originalPosition = game.getPlayerPosition();

        KeyEvent event = new KeyEvent(
                KeyEvent.KEY_PRESSED, "a", "A", KeyCode.A,
                false, false, false, false);

        main.handleKeyPress(event, controller, game);

        assertEquals(
                new Position(originalPosition.row(), originalPosition.col() - 1),
                game.getPlayerPosition());
    }

    /**
     * Tests that pressing S moves the player south.
     */
    @Test
    void testHandleKeyPressSwithNoObstacle() {
        game.setPlayerPosition(new Position(12, 13));
        Position originalPosition = game.getPlayerPosition();

        KeyEvent event = new KeyEvent(
                KeyEvent.KEY_PRESSED, "s", "S", KeyCode.S,
                false, false, false, false);

        main.handleKeyPress(event, controller, game);

        assertEquals(
                new Position(originalPosition.row() + 1, originalPosition.col()),
                game.getPlayerPosition());
    }

    /**
     * Tests that pressing D moves the player east.
     */
    @Test
    void testHandleKeyPressDwithNoObstacle() {
        game.setPlayerPosition(new Position(12, 13));
        Position originalPosition = game.getPlayerPosition();

        KeyEvent event = new KeyEvent(
                KeyEvent.KEY_PRESSED, "d", "D", KeyCode.D,
                false, false, false, false);

        main.handleKeyPress(event, controller, game);

        assertEquals(
                new Position(originalPosition.row(), originalPosition.col() + 1),
                game.getPlayerPosition());
    }
}
