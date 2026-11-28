
package game;

import game.audio.AudioManager;
import game.audio.Sound;
import game.engine.CollisionChecker;
import game.engine.GameController;
import game.engine.GameState;
import game.entity.*;
import game.map.*;
import game.ui.GameRenderer;
import javafx.scene.canvas.Canvas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages the game and its background collision-checking threads.
 * Starts and stops the reward and enemy checkers.
 *
 * @author Sarah Zeng
 */
public class Game {

    /** Shortest wait between power-core spawns, in ticks. */
    private static final int CORE_MIN_SPAWN_TICKS = 15;

    /** Longest wait between power-core spawns, in ticks. */
    private static final int CORE_MAX_SPAWN_TICKS = 25;

    /** Ticks a power core stays on the board. */
    private static final int CORE_LIFESPAN_TICKS = 50;

    /** Points awarded by a power core. */
    private static final int CORE_VALUE = 20;

    /** The controller managing the game state and score. */
    private GameController gameController;

    /** The player entity. */
    private Player player;

    /** The map structures that form the board. */
    private List<MapStructure> structures;

    /** The game world containing the map and movement information. */
    private GameWorld world;

    /** The regular rewards available on the board. */
    private List<Reward> rewards;

    /** The bonus rewards available on the board. */
    private List<BonusReward> bonusRewards;

    /** The static enemies available on the board. */
    private List<StaticEnemy> enemies;

    /** The moving enemies available on the board. */
    private List<MovingEnemy> movingEnemies;

    /** The collision checker. */
    private CollisionChecker collisionChecker;

    /** The collision checker thread. */
    private Thread collisionThread;

    /** The game renderer. */
    private GameRenderer gameRenderer;

    /** The game renderer thread. */
    private Thread gameRendererThread;

    /** Used to pick a random free cell for a respawned power core. */
    private final Random random = new Random();

    /** Ticks left until the next power core spawns. */
    private int ticksUntilCoreSpawn;

    /** True if a power core was active on the previous tick. */
    private boolean coreWasActive;

    /** Number of ticks elapsed, used for enemy movement cadence. */
    private long enemyTick;

    /**
     * Creates a game with the given player.
     *
     * @param player the player entity
     * @param canvas the canvas used to render the game
     */
    public Game(Player player , Canvas canvas) {
        this.gameController = new GameController();
        this.player = player;

        this.rewards = new ArrayList<>();
        this.bonusRewards = new CopyOnWriteArrayList<>();
        this.enemies = new ArrayList<>();
        this.movingEnemies = new ArrayList<>();

        this.ticksUntilCoreSpawn = randomSpawnInterval();
        this.coreWasActive = false;
    }

    /**
     * Adds a regular reward to the game.
     *
     * @param reward the reward to add
     */
    public void addReward(Reward reward) {
        if (reward != null) {
            rewards.add(reward);
        }
    }

    /**
     * Adds a bonus reward to the game.
     *
     * @param reward the bonus reward to add
     */
    public void addBonusReward(BonusReward reward) {
        if (reward != null) {
            bonusRewards.add(reward);
        }
    }

    /**
     * Adds a static enemy to the game.
     *
     * @param enemy the static enemy to add
     */
    public void addEnemy(StaticEnemy enemy) {
        if (enemy != null) {
            enemies.add(enemy);
        }
    }

    /**
     * Adds a moving enemy to the game.
     *
     * @param enemy the moving enemy to add
     */
    public void addMovingEnemy(MovingEnemy enemy) {
        if (enemy != null) {
            movingEnemies.add(enemy);
        }
    }

    /**
     * Adds a map structure to the game.
     *
     * @param structure the structure to add
     */
    public void addMapStructure(MapStructure structure) {
        if (structure != null) {
            structures.add(structure);
        }
    }

    /**
     * Sets the game world and loads its map structures.
     *
     * @param world the generated game world
     */
    public void setWorld(GameWorld world) {
        this.world = world;
        this.structures = world.getAllStructures();
    }

    /**
     * Attempts to move the player in the given direction.
     *
     * @param direction the direction in which the player should move
     * @return true if the player moved successfully, false otherwise
     */
    public boolean movePlayer(Direction direction) {
        if (world == null || direction == null || player == null) {
            return false;
        }

        return player.move(direction, world);
    }

    /**
     * Starts the game and its background threads.
     *
     * @param canvas the canvas used to render the game
     */
    public void start(Canvas canvas) {
        gameController.startGame();
        AudioManager.startMusic();
        this.GenerateGame();

        collisionChecker = new CollisionChecker(
                player, rewards, bonusRewards, enemies, movingEnemies, gameController, world);
        collisionThread = new Thread(collisionChecker);
        collisionThread.start();

        gameRenderer = new GameRenderer(
                canvas, gameController, player, rewards, bonusRewards,
                enemies, movingEnemies, structures);
        gameRendererThread = new Thread(gameRenderer);
        gameRendererThread.start();
    }

    /**
     * Stops the game and its background threads.
     */
    public void stop() {
        gameController.pauseGame();
        AudioManager.stopMusic();

        if (collisionChecker != null) {
            collisionChecker.stop();
        }

        if (gameRenderer != null) {
            gameRenderer.stop();
        }

        if (collisionThread != null) {
            collisionThread.interrupt();
        }

        if (gameRendererThread != null) {
            gameRendererThread.interrupt();
        }
    }

    public void restart( Canvas canvas) {
        
        EndGame();
        start(canvas);
    
    }

    public void EndGame()
    {
        stop();
        gameController.EndGame();
        this.player = new Player(new Position(1, 1));
        this.rewards = new ArrayList<>();
        this.bonusRewards = new CopyOnWriteArrayList<>();
        this.enemies = new ArrayList<>();
        this.movingEnemies = new ArrayList<>();
    }

   public  void MainMenu( Canvas canvas) {
        EndGame();
        this.gameController.EndGame(); 
    } 

    public void GenerateGame() {
        setWorld(MapGenerator.generate());

        for (Position position : world.getBlueprintSpawns()) {
            this.addReward(new Reward(position, 10));
        }

        for (Position position : world.getVirusSpawns()) {
            this.addEnemy(new StaticEnemy(position, 10));
        }

        List<Position> humanSpawns = world.getHumanSpawns();
        EnemyType[] types = EnemyType.values();

        for (int i = 0; i < humanSpawns.size() && i < types.length; i++) {
            this.addMovingEnemy(new MovingEnemy(humanSpawns.get(i), types[i]));
        }

        enemyTick = 0;
    }
    /**
     * Advances the power-core lifecycle by one tick. A core spawns after
     * 15-25 ticks, lives for 8 ticks and only one is active at a time.
     */
    public void tickPowerCores() {
        if (gameController.getGameState() != GameState.PLAYING) {
            return;
        }

        BonusReward active = activeBonusReward();

        if (active != null) {
            coreWasActive = true;
            active.tick();

            if (active.isExpired()) {
                bonusRewards.remove(active);
                coreWasActive = false;
                ticksUntilCoreSpawn = randomSpawnInterval();
            }
            return;
        }

        if (coreWasActive) {
            coreWasActive = false;
            ticksUntilCoreSpawn = randomSpawnInterval();
            return;
        }

        if (ticksUntilCoreSpawn > 0) {
            ticksUntilCoreSpawn--;
        }

        if (ticksUntilCoreSpawn == 0) {
            spawnBonusReward();
        }
    }

    /**
     * Moves every active enemy according to its type. Enemies never share
     * a cell and cannot pass through walls or barriers.
     */
    public void tickEnemies() {
        if (gameController.getGameState() != GameState.PLAYING) {
            return;
        }

        enemyTick++;

        for (MovingEnemy enemy : movingEnemies) {
            if (enemy == null || !enemy.isActive() || !enemy.shouldMove(enemyTick)) {
                continue;
            }

            Position next = enemy.nextStep(player.getPosition(), world);

            if (next.equals(enemy.getPosition())
                    || isOccupiedByEnemy(next, enemy)) {
                continue;
            }

            enemy.setPosition(next);
        }
    }

    /**
     * Tells whether another enemy already stands on a cell.
     *
     * @param position the cell to check
     * @param self     the enemy asking
     * @return true if another active enemy occupies the cell
     */
    private boolean isOccupiedByEnemy(Position position, MovingEnemy self) {
        for (MovingEnemy other : movingEnemies) {
            if (other != self && other != null && other.isActive()
                    && position.equals(other.getPosition())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the active power core, if there is one.
     *
     * @return the active core, or null
     */
    private BonusReward activeBonusReward() {
        for (BonusReward reward : bonusRewards) {
            if (reward != null && reward.isActive()) {
                return reward;
            }
        }
        return null;
    }

    /**
     * Places a power core on a random free cell.
     */
    private void spawnBonusReward() {
        Position position = randomFreeCell();
        if (position == null) {
            return;
        }

        bonusRewards.add(new BonusReward(position, CORE_VALUE, CORE_LIFESPAN_TICKS));
        AudioManager.play(Sound.CORE_SPAWN);
    }

    /**
     * Picks a random wait until the next power-core spawn.
     *
     * @return a number of ticks between 15 and 25
     */
    private int randomSpawnInterval() {
        return CORE_MIN_SPAWN_TICKS
                + random.nextInt(CORE_MAX_SPAWN_TICKS - CORE_MIN_SPAWN_TICKS + 1);
    }

    /**
     * Picks a random cell that is walkable and not occupied.
     *
     * @return a free position, or null if none was found
     */
    private Position randomFreeCell() {
        if (world == null) {
            return null;
        }

        for (int attempt = 0; attempt < 100; attempt++) {
            Position position = new Position(
                    random.nextInt(world.getRows()),
                    random.nextInt(world.getCols()));

            if (isFree(position)) {
                return position;
            }
        }
        return null;
    }

    /**
     * Tells whether nothing occupies a cell.
     *
     * @param position the cell to check
     * @return true if the cell is walkable and empty
     */
    private boolean isFree(Position position) {
        if (world.isBlocked(position)) {
            return false;
        }
        if (player != null && position.equals(player.getPosition())) {
            return false;
        }
        for (Reward reward : rewards) {
            if (reward != null && reward.isActive()
                    && position.equals(reward.getPosition())) {
                return false;
            }
        }
        for (BonusReward reward : bonusRewards) {
            if (reward != null && reward.isActive()
                    && position.equals(reward.getPosition())) {
                return false;
            }
        }
        for (StaticEnemy enemy : enemies) {
            if (enemy != null && enemy.isActive()
                    && position.equals(enemy.getPosition())) {
                return false;
            }
        }
        for (MovingEnemy enemy : movingEnemies) {
            if (enemy != null && enemy.isActive()
                    && position.equals(enemy.getPosition())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the power cores currently on the board, including expired ones.
     *
     * @return a read-only view of the power-core list
     */
    public List<BonusReward> getBonusRewards() {
        return Collections.unmodifiableList(bonusRewards);
    }

    /**
     * Returns the game controller.
     *
     * @return the game's controller
     */
    public GameController getGameController() {
        return gameController;
    }

    public GameRenderer getGameRenderer() {
        return gameRenderer;
    }

    public Canvas getCanvas() {
        return gameRenderer.getCanvas();
    }

    /**
     * Returns the player's current score.
     *
     * @return the current score
     */
    public int getScore() {
        return gameController.getScore();
    }

    public Position getPlayerPosition() {
        return player.getPosition();
    }

    public void setPlayerPosition(Position position) {
        player.setPosition(position);
    }
}
