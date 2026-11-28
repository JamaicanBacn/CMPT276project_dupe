package game;

import game.engine.GameController;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the integration of the game timer in the Main class.
 * Verifies that the timer updates according to the game state.
 *
 * @author Sarah Zeng
 */
public class MainTimerTest {

    private Main main;
    private GameController controller;

    /**
     * Initializes the Main instance and game controller
     * before each test.
     */
    @BeforeEach
    void setUp() {
        main = new Main();
        controller = new GameController();
    }

    /**
     * Tests that the timer advances when the game is PLAYING.
     */
    @Test
    void testTimerUpdatesWhenPlaying() throws InterruptedException {
        controller.startGame();

        Thread.sleep(200);

        main.updateGameTimer(controller);

        assertTrue(controller.getGameTimer().getElapsed() > 0);
    }

    /**
     * Tests that the timer does not advance when the game is paused.
     */
    @Test
    void testTimerDoesNotUpdateWhenPaused() throws InterruptedException {
        controller.startGame();

        Thread.sleep(200);
        main.updateGameTimer(controller);

        float previousTime = controller.getGameTimer().getElapsed();

        controller.pauseGame();

        Thread.sleep(200);
        main.updateGameTimer(controller);

        assertEquals(previousTime,
                controller.getGameTimer().getElapsed(), 0.001f);
    }
}