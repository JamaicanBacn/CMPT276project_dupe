package game.ui;

import game.engine.GameController;
import game.entity.*;
import game.map.Cell;
import game.map.CellType;
import game.map.MapStructure;

import java.util.List;

import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

/**
 * Handles the game's rendering loop.
 * Clears and redraws the game board and entities every tick.
 *
 * @author Sarah Zeng
 */
public class GameRenderer implements Runnable {
    private static final int TICK_DELAY = 150;

    private final Canvas canvas;

    private final Entity player;
    private final List<Reward> rewards;
    private final List<BonusReward> bonusRewards;
    private final List<StaticEnemy> enemies;
    private final List<MovingEnemy> movingEnemies;
    private final List<MapStructure> mapStructures;

    private final GameController controller;

    private volatile boolean running = true;

    /**
     * Creates a GameRenderer with the canvas, player, and entity collections
     * required to render the game.
     *
     * @param canvas        the canvas used to render the game
     * @param controller    the game controller providing access to game state
     * @param player        the player entity
     * @param rewards       the list of regular rewards
     * @param bonusRewards  the list of bonus rewards
     * @param enemies       the list of static enemies
     * @param movingEnemies the list of moving enemies
     * @param mapStructures the list of map structures
     */
    public GameRenderer(Canvas canvas, GameController controller, Entity player,
            List<Reward> rewards,
            List<BonusReward> bonusRewards,
            List<StaticEnemy> enemies,
            List<MovingEnemy> movingEnemies,
            List<MapStructure> mapStructures) {

        this.canvas = canvas;
        this.controller = controller;
        this.player = player;
        this.rewards = rewards;
        this.bonusRewards = bonusRewards;
        this.enemies = enemies;
        this.movingEnemies = movingEnemies;
        this.mapStructures = mapStructures;
    }

    public Canvas getCanvas() {
        return canvas;
    }

    /**
     * Runs the rendering loop on a background thread.
     */
    @Override
    public void run() {
        while (running) {

            Platform.runLater(() -> {
                if (!running) {
                    return;
                }

                // Redraw everything
                render();
            });

            try {
                Thread.sleep(TICK_DELAY);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    /**
     * Clears the canvas and redraws entities.
     */
    private void render() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Clear screen
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (MapStructure structure : mapStructures) {
            if (structure instanceof Cell
                    && ((Cell) structure).getType() == CellType.EXIT
                    && controller.getBlueprints() >= 10) {
                structure.setSprite(Sprites.EXIT);

            }
            structure.draw(gc);
        }

        for (Reward reward : rewards) {
            if (reward.isActive()) {
                reward.draw(gc);
            }
        }

        for (BonusReward reward : bonusRewards) {
            if (reward.isActive()) {
                reward.draw(gc);
            }
        }

        for (StaticEnemy enemy : enemies) {
            if (enemy.isActive()) {
                enemy.draw(gc);
            }
        }

        for (MovingEnemy enemy : movingEnemies) {
            if (enemy.isActive()) {
                enemy.draw(gc);
            }
        }

        if (player != null && player.isActive()) {
            player.draw(gc);
        }
    }

    /**
     * Stops the rendering loop.
     */
    public void stop() {
        running = false;
    }

    public boolean getRunning() {
        return running;
    }
}
