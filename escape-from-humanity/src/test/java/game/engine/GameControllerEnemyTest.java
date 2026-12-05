
package game.engine;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.JavaFxTestSupport;
import game.entity.StaticEnemy;
import game.entity.EnemyType;
import game.entity.MovingEnemy;
import game.map.Position;

/**
 * Tests the enemy handling functionality in GameController.
 * Verifies that static and moving enemies are handled correctly
 * when they encounter the player.
 *
 * @author Sarah Zeng
 */
class GameControllerEnemyTest {

    private GameController controller;

    /**
     * Initializes a new GameController and Player before each test.
     */
    @BeforeEach
    void setUp() {
        JavaFxTestSupport.init();
        controller = new GameController();
        controller.startGame();
    }

    /**
     * Tests that enemies are ignored when the game is stopped.
     */
    @Test
    void testHandleEnemyWhenGameStopped() {
        controller.pauseGame();

        StaticEnemy enemy = new StaticEnemy(new Position(0, 0), 10);

        controller.handleEnemy(enemy);
        assertEquals(0, controller.getScore());
    }

    /**
     * Tests that a null enemy is ignored without changing the score.
     */
    @Test
    void testHandleNullEnemy() {
        controller.handleEnemy(null);
        assertEquals(0, controller.getScore());
    }

    /**
     * Tests that an already interacted enemy cannot be interacted
     * with again or affect the score.
     */
    @Test
    void testHandleAlreadyInteractedEnemy() {
        StaticEnemy enemy = new StaticEnemy(new Position(0, 0), 10);
        enemy.interact();

        controller.handleEnemy(enemy);

        assertEquals(0, controller.getScore());
    }

    /**
     * Tests that moving enemies are ignored when the game is stopped.
     */
    @Test
    void testHandleMovingEnemyWhenGameStopped() {
        controller.pauseGame();
        MovingEnemy enemy = new MovingEnemy(new Position(0, 0), EnemyType.ENEMY_1);

        controller.handleMovingEnemy(enemy);
        assertEquals(controller.getGameState(), GameState.PAUSED);
    }

    /**
     * Tests that a null moving enemy is ignored without changing the score.
     */
    @Test
    void testHandleNullMovingEnemy() {
        controller.handleMovingEnemy(null);

        assertEquals(controller.isDefeated(), false);
        assertEquals(controller.getGameState(), GameState.PLAYING);
    }

    /**
     * Tests that an already interacted moving enemy cannot be interacted
     * with again or affect the score.
     */
    @Test
    void testHandleAlreadyInteractedMovingEnemy() {
        MovingEnemy enemy = new MovingEnemy(new Position(0, 0), EnemyType.ENEMY_1);
        enemy.delete();

        controller.handleMovingEnemy(enemy);

        assertEquals(controller.getGameState(), GameState.PLAYING);
    }

}
