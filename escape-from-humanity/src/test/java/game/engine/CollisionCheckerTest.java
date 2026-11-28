package game.engine;

import game.entity.*;
import game.map.*;
import game.JavaFxTestSupport;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the CollisionChecker thread's execution, stopping,
 * game state handling, and interruption behaviour.
 *
 * @author Sarah Zeng
 */
class CollisionCheckerTest {

    private Player player;
    private GameController gameController;
    private GameWorld world;

    private List<Reward> rewards;
    private List<BonusReward> bonusRewards;
    private List<StaticEnemy> enemies;
    private List<MovingEnemy> movingEnemies;

    private CollisionChecker checker;

    @BeforeEach
    void setUp() {
        JavaFxTestSupport.init();

        world = MapGenerator.generate();

        player = new Player(world.getStart());
        gameController = new GameController();

        rewards = new ArrayList<>();
        bonusRewards = new ArrayList<>();
        enemies = new ArrayList<>();
        movingEnemies = new ArrayList<>();

        checker = new CollisionChecker(
                player,
                rewards,
                bonusRewards,
                enemies,
                movingEnemies,
                gameController,
                world);
    }

    @Test
    void testRun() throws InterruptedException {
        Thread thread = new Thread(checker);
        thread.start();

        assertTrue(thread.isAlive());

        checker.stop();
        thread.join(1000);
    }

    @Test
    void testStop() throws InterruptedException {
        Thread thread = new Thread(checker);
        thread.start();

        Thread.sleep(200);

        checker.stop();
        thread.join(1000);

        assertFalse(thread.isAlive());
    }

    @Test
    void testGameState() throws InterruptedException {
        Thread thread = new Thread(checker);
        thread.start();

        gameController.startGame();

        Thread.sleep(200);
        assertTrue(thread.isAlive());

        checker.stop();
        thread.join(1000);

        assertFalse(thread.isAlive());
    }

    @Test
    void testInterrupted() throws InterruptedException {
        Thread thread = new Thread(checker);
        thread.start();

        Thread.sleep(200);

        thread.interrupt();
        thread.join(1000);

        assertFalse(thread.isAlive());
        assertTrue(thread.isInterrupted());
    }
}