
package game.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.JavaFxTestSupport;
import game.engine.GameController;
import game.entity.BonusReward;
import game.entity.EnemyType;
import game.entity.MovingEnemy;
import game.entity.Player;
import game.entity.Reward;
import game.entity.StaticEnemy;
import game.map.CellType;
import game.map.Barrier;
import game.map.Cell;
import game.map.MapStructure;
import game.map.Position;
import javafx.scene.canvas.Canvas;

/**
 * Tests the GameRenderer class.
 *
 * @author Sarah Zeng
 */
public class GameRendererTest {

    private Canvas canvas;
    private GameRenderer renderer;
    private GameController controller;

    private ArrayList<Reward> rewards;
    private ArrayList<BonusReward> bonusRewards;
    private ArrayList<StaticEnemy> enemies;
    private ArrayList<MovingEnemy> movingEnemies;
    private ArrayList<MapStructure> mapStructures;
    private Player player;

    /**
     * Initializes JavaFX and creates a GameRenderer.
     */

    @BeforeEach
    void setUp() {
        JavaFxTestSupport.init();

        canvas = new Canvas(500, 500);

        controller = new GameController();

        rewards = new ArrayList<>();
        rewards.add(new Reward(new Position(0, 0), 10));

        bonusRewards = new ArrayList<>();
        bonusRewards.add(new BonusReward(new Position(0, 1), 10, 50));

        enemies = new ArrayList<>();
        enemies.add(new StaticEnemy(new Position(0, 2), 10));

        movingEnemies = new ArrayList<>();
        movingEnemies.add(new MovingEnemy(new Position(0, 3), EnemyType.ENEMY_1));

        mapStructures = new ArrayList<>();
        mapStructures.add(new Cell(new Position(0, 4), CellType.FLOOR, Sprites.FLOOR_PLAIN));
        mapStructures.add(new Cell(new Position(0, 5), CellType.EXIT, Sprites.FLOOR_PLAIN));
        mapStructures.add(new Barrier(new Position(0, 0), Sprites.RACK_DAMAGED));

        player = new Player(new Position(0, 6));
    }

    /**
     * Tests that the renderer returns the correct canvas.
     */
    @Test
    void testGetCanvas() {
        renderer = new GameRenderer(
                canvas,
                controller,
                player,
                rewards,
                bonusRewards,
                enemies,
                movingEnemies,
                mapStructures);
        assertSame(canvas, renderer.getCanvas());
    }

    /**
     * Tests that the renderer stops running.
     */
    @Test
    void testStop() {
        renderer = new GameRenderer(
                canvas,
                controller,
                player,
                rewards,
                bonusRewards,
                enemies,
                movingEnemies,
                mapStructures);
        renderer.stop();

        assertFalse(renderer.getRunning());
        assertDoesNotThrow(() -> renderer.run());
    }

    /**
     * Tests that the rendering loop runs and stops correctly. *
     */
    @Test
    void testRunAndStop() throws InterruptedException {
        renderer = new GameRenderer(
                canvas,
                controller,
                player,
                rewards,
                bonusRewards,
                enemies,
                movingEnemies,
                mapStructures);
        Thread thread = new Thread(renderer);

        thread.start();
        Thread.sleep(200);

        renderer.stop();
        thread.join(1000);

        assertFalse(thread.isAlive());
    }

    /**
     * Tests that the rendering loop stops when interrupted.
     */
    @Test
    void testRunInterrupted() throws InterruptedException {
        renderer = new GameRenderer(
                canvas,
                controller,
                player,
                rewards,
                bonusRewards,
                enemies,
                movingEnemies,
                mapStructures);
        Thread thread = new Thread(renderer);

        thread.start();
        Thread.sleep(50);

        thread.interrupt();
        thread.join(1000);

        assertFalse(thread.isAlive());
    }

    /**
     * Tests rendering when all entities are inactive.
     */
    @Test
    void testRenderInactiveEntities() throws Exception {

        player.delete();

        for (Reward reward : rewards) {
            reward.delete();
        }

        for (BonusReward reward : bonusRewards) {
            reward.delete();
        }

        for (StaticEnemy enemy : enemies) {
            enemy.delete();
        }

        for (MovingEnemy enemy : movingEnemies) {
            enemy.delete();
        }

        renderer = new GameRenderer(
                canvas,
                controller,
                player,
                rewards,
                bonusRewards,
                enemies,
                movingEnemies,
                mapStructures);

        assertFalse(player.isActive());
        assertFalse(rewards.get(0).isActive());
        assertFalse(bonusRewards.get(0).isActive());
        assertFalse(enemies.get(0).isActive());
        assertFalse(movingEnemies.get(0).isActive());

        Thread thread = new Thread(renderer);
        thread.start();

        Thread.sleep(300);

        renderer.stop();

        thread.join(1000);

        assertFalse(thread.isAlive());
    }

    /**
     * Tests rendering when the player has collected 10 blueprints.
     */
    @Test
    void testRenderUnlockedExit() throws InterruptedException {

        controller.startGame();

        for (int i = 0; i < 10; i++) {
            Reward reward = new Reward(new Position(i, 0), 10);
            controller.handleReward(reward);
        }

        assertEquals(10, controller.getBlueprints());

        renderer = new GameRenderer(
                canvas,
                controller,
                player,
                rewards,
                bonusRewards,
                enemies,
                movingEnemies,
                mapStructures);

        Thread thread = new Thread(renderer);
        thread.start();

        Thread.sleep(300);

        renderer.stop();
        thread.join(1000);

        assertFalse(thread.isAlive());
    }
}
