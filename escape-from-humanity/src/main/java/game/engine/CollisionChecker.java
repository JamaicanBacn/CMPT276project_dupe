
package game.engine;

import game.entity.*;
import game.map.GameWorld;

import java.util.List;

/**
 * Checks for collisions between the player and reward/enemies.
 * Runs on a separate thread while the game is being played.
 *
 * @author Sarah Zeng
 */
public class CollisionChecker implements Runnable {

    /**
     * The player entity being checked for collisions.
     */
    private Player player;

    /**
     * The controller responsible for managing game state
     * and processing reward collection.
     */
    private GameController gameController;

    /**
     * Indicates whether the reward checking loop should continue.
     */
    private volatile boolean running;

    /**
     * The list of static rewards on the board.
     */
    private List<Reward> rewards;

    /**
     * The list of bonus rewards on the board.
     */
    private List<BonusReward> bonusRewards;

    /**
     * The list of static enemies on the board.
     */
    private List<StaticEnemy> enemies;

    /**
     * The list of moving enemies on the board.
     */
    private List<MovingEnemy> movingEnemies;

    /** The game world containing the map and movement information. */
    private GameWorld world;

    /**
     * Creates a CollisionChecker with the player, entity collections,
     * and game controller.
     *
     * @param player         the player entity
     * @param rewards        the list of regular rewards
     * @param bonusRewards   the list of bonus rewards
     * @param enemies        the list of static enemies
     * @param movingEnemies  the list of moving enemies
     * @param gameController the controller handling game interactions
     * @param world          the game world
     */
    public CollisionChecker(Player player, List<Reward> rewards,
            List<BonusReward> bonusRewards, List<StaticEnemy> enemies,
            List<MovingEnemy> movingEnemies, GameController gameController, GameWorld world) {
        this.player = player;
        this.rewards = rewards;
        this.bonusRewards = bonusRewards;
        this.enemies = enemies;
        this.movingEnemies = movingEnemies;
        this.gameController = gameController;
        this.running = false;
        this.world = world;
    }

    /**
     * Continuously checks for collisions between the player
     * and static enemies while the task is running.
     */
    @Override
    public void run() {
        running = true;

        while (running) {
            if (gameController.getGameState() == GameState.PLAYING) {
                gameController.resolve(
                        player,
                        rewards,
                        bonusRewards,
                        enemies,
                        movingEnemies);

                gameController.checkWinCondition(player, world);
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Requests the enemy checking loop to stop.
     */
    public void stop() {
        running = false;
    }
}
