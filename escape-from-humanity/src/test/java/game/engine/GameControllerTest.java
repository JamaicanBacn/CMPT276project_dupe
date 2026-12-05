package game.engine;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.JavaFxTestSupport;
import game.entity.Reward;
import game.map.Position;

public class GameControllerTest {
    private GameController controller;

    /**
     * Initializes a new GameController before each test.
     */
    @BeforeEach
    void setUp() {
        controller = new GameController();
    }

    /**
     * Tests that a playing game can be paused.
     */
    @Test
    void testPauseGame() {
        controller.startGame();

        controller.pauseGame();

        assertEquals(GameState.PAUSED, controller.getGameState());
    }

    /**
     * Tests that pausing a game in the menu does not
     * change its game state.
     */
    @Test
    void testPauseGameWhenNotPlaying() {
        controller.pauseGame();

        assertEquals(GameState.MENU, controller.getGameState());
    }

    /**
     * Tests that a paused game can be resumed.
     */
    @Test
    void testResumeGame() {
        controller.startGame();
        controller.pauseGame();

        controller.resumeGame();

        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that resuming a game that is not paused
     * does not change its game state.
     */
    @Test
    void testResumeGameWhenNotPaused() {
        controller.startGame();

        controller.resumeGame();

        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that ending a game resets the game state,
     * score, and blueprint count.
     */
    @Test
    void testEndGame() {
        JavaFxTestSupport.init();
        controller.startGame();

        Reward reward = new Reward(new Position(0, 0), 5);
        controller.handleReward(reward);

        controller.EndGame();

        assertEquals(GameState.MENU, controller.getGameState());
        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that the game timer is returned correctly.
     */
    @Test
    void testGetGameTimer() {
        assertNotNull(controller.getGameTimer());
    }
}
