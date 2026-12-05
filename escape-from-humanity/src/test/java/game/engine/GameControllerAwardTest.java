
package game.engine;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.JavaFxTestSupport;
import game.entity.Reward;
import game.entity.BonusReward;
import game.entity.Player;
import game.map.GameWorld;
import game.map.MapGenerator;
import game.map.Position;

/**
 * Tests the reward handling functionality in GameController.
 * Verifies that rewards are handled correctly based on the game state,
 * reward validity, and reward type, including point and blueprint updates.
 *
 * @author Sarah Zeng
 */
class GameControllerAwardTest {

    private GameController controller;

    /**
     * Initializes a new GameController before each test.
     */
    @BeforeEach
    void setUp() {
        JavaFxTestSupport.init();
        controller = new GameController();
    }

    /**
     * Tests that rewards are ignored when the game is stopped.
     */
    @Test
    void testHandleRewardWhenGameStopped() {
        Reward reward = new Reward(new Position(0, 0), 5);

        controller.handleReward(reward);

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
        assertFalse(reward.isCollected());
    }

    /**
     * Tests that a null reward is ignored without changing
     * the score or blueprint count.
     */
    @Test
    void testHandleNullReward() {
        controller.startGame();

        controller.handleReward(null);

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that an already collected reward cannot be
     * collected again or award additional points.
     */
    @Test
    void testHandleAlreadyCollectedReward() {
        controller.startGame();

        Reward reward = new Reward(new Position(0, 0), 5);
        reward.interact();

        controller.handleReward(reward);

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that collecting a regular reward adds points
     * and increments the blueprint count.
     */
    @Test
    void testHandleRegularReward() {
        controller.startGame();

        Reward reward = new Reward(new Position(0, 0), 5);

        controller.handleReward(reward);

        assertEquals(5, controller.getScore());
        assertEquals(1, controller.getBlueprints());
        assertTrue(reward.isCollected());
    }

    /**
     * Tests that collecting a bonus reward adds points
     * without incrementing the blueprint count.
     */
    @Test
    void testHandleBonusReward() {
        controller.startGame();

        BonusReward reward = new BonusReward(new Position(0, 0), 10, 100);

        controller.handleReward(reward);

        assertEquals(10, controller.getScore());
        assertEquals(0, controller.getBlueprints());
        assertTrue(reward.isCollected());
    }

    /**
     * Tests that the player wins after collecting 10 blueprints
     * and reaching the exit.
     */
    @Test
    void testCheckWinCondition() {
        controller.startGame();

        for (int i = 0; i < 10; i++) {
            Reward reward = new Reward(new Position(0, 0), 5);
            controller.handleReward(reward);
        }

        GameWorld world = MapGenerator.generate();
        Player player = new Player(world.getExit());

        controller.checkWinCondition(player, world);

        assertEquals(GameState.WON, controller.getGameState());
    }

    /**
     * Tests that the blueprint completion condition does not
     * trigger again after the completion sound has already played.
     */
    @Test
    void testHandleRewardAfterBlueprintComplete() {
        controller.startGame();

        for (int i = 0; i < 10; i++) {
            Reward reward = new Reward(new Position(0, i), 5);
            controller.handleReward(reward);
        }

        Reward extraReward = new Reward(new Position(1, 0), 5);
        controller.handleReward(extraReward);

        assertEquals(11, controller.getBlueprints());
        assertEquals(55, controller.getScore());
    }

    /**
     * Tests that the player cannot win without collecting
     * at least 10 blueprints, even after reaching the exit.
     */
    @Test
    void testCheckWinConditionInsufficientBlueprints() {
        controller.startGame();

        Reward reward = new Reward(new Position(0, 0), 5);
        controller.handleReward(reward);

        GameWorld world = MapGenerator.generate();
        Player player = new Player(world.getExit());

        controller.checkWinCondition(player, world);

        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that the player cannot win without reaching
     * the exit, even after collecting 10 blueprints.
     */
    @Test
    void testCheckWinConditionPlayerNotAtExit() {
        controller.startGame();

        GameWorld world = MapGenerator.generate();
        Player player = new Player(world.getStart());

        for (int i = 0; i < 10; i++) {
            Reward reward = new Reward(new Position(0, 0), 5);
            controller.handleReward(reward);
        }

        controller.checkWinCondition(player, world);

        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that the win condition is ignored when
     * the game is not currently playing.
     */
    @Test
    void testCheckWinConditionWhenGameNotPlaying() {
        GameWorld world = MapGenerator.generate();
        Player player = new Player(world.getExit());

        controller.checkWinCondition(player, world);

        assertEquals(GameState.MENU, controller.getGameState());
    }
}
