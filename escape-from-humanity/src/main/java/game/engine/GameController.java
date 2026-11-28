
package game.engine;

import game.audio.AudioManager;
import game.audio.Sound;
import game.entity.BonusReward;
import game.entity.MovingEnemy;
import game.entity.Reward;
import game.entity.StaticEnemy;
import game.entity.Player;
import game.map.GameWorld;
import game.map.Position;

import java.util.List;

/**
 * Controls the game state and coordinates game interactions.
 * Manages reward collection and the player's upgrade points.
 *
 * @author Sarah Zeng
 */
public class GameController {

    /** Current state of the game. */
    private GameState gameState;

    /** Manages the player's upgrade points. */
    private PointsSystem pointsSystem;

    /** Number of blueprints collected so far. */
    private int blueprints;

    /** True once the completion sound has played this run. */
    private boolean blueprintCompletePlayed;

    /** Tracks the elapsed time while the game is being played. */
    private Timer gameTimer = new Timer();

    /**
     * Creates a game controller and initializes the game.
     */
    public GameController() {
        pointsSystem = new PointsSystem();
        gameState = GameState.MENU;
        blueprints = 0;
        blueprintCompletePlayed = false;
    }

    /**
     * Starts a new game and resets the player's score.
     */
    public void startGame() {
        pointsSystem.reset();
        blueprints = 0;
        blueprintCompletePlayed = false;

        gameTimer.reset();
        gameTimer.start();

        gameState = GameState.PLAYING;
    }

    /**
     * Pauses the current game.
     */
    public void pauseGame() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
            gameTimer.stop();
        }
    }

    /**
     * Resumes a paused game.
     */
    public void resumeGame() {
        if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
            gameTimer.start();
        }
    }

    public void EndGame() {
        gameState = GameState.MENU;
        gameTimer.stop();
        
        pointsSystem.reset();
        blueprints = 0;
        blueprintCompletePlayed = false;

        gameTimer.reset();
        gameState = GameState.MENU;
    }

    /**
     * Checks whether the player has reached the exit with enough blueprints.
     *
     * If the player has collected at least 100 points and reached
     * the exit position, the game state is changed to WON.
     */
    public void checkWinCondition(Player player, GameWorld gameWorld) {

        if (gameState != GameState.PLAYING) {
            return;
        }

        if (getBlueprints() >= 10
                && player.getPosition().equals(gameWorld.getExit())) {

            gameState = GameState.WON;
            gameTimer.stop();
            AudioManager.play(Sound.WIN);
            AudioManager.stopMusic();
        }
    }

    /**
     * Handles collecting a regular reward.
     * Adds the reward's value to the player's score
     * and marks the reward as collected.
     *
     * @param reward the reward collected by the player
     */
    public void handleReward(Reward reward) {
        if (gameState != GameState.PLAYING
                || reward == null
                || reward.isCollected()) {
            return;
        }

        int points = reward.getValue();

        reward.interact();
        pointsSystem.addPoints(points);
        AudioManager.play(Sound.BLUEPRINT_PICKUP);

        if (!(reward instanceof BonusReward)) {
            blueprints++;

            if (blueprints >= 10 && !blueprintCompletePlayed) {
                blueprintCompletePlayed = true;
                AudioManager.play(Sound.BLUEPRINT_COMPLETE);
            }
        }
    }

    /**
     * Processes an enemy collision and deducts its point penalty.
     *
     * @param enemy the enemy triggered by the player
     */
    public void handleEnemy(StaticEnemy enemy) {
        if (gameState != GameState.PLAYING
                || enemy == null
                || !enemy.isActive()) {
            return;
        }

        int points = enemy.getDeductPoint();

        enemy.interact();
        pointsSystem.addPoints(-points);
        AudioManager.play(Sound.VIRUS_HIT);
    }

    /**
     * Ends the game when a moving enemy catches the player.
     *
     * @param enemy the moving enemy that reached the player
     */
    public void handleMovingEnemy(MovingEnemy enemy) {
        if (gameState != GameState.PLAYING
                || enemy == null
                || !enemy.isActive()) {
            return;
        }

        enemy.gameEnd();
        gameState = GameState.LOST;
        AudioManager.play(Sound.LOSE);
        AudioManager.stopMusic();
    }

    /**
     * Returns the number of blueprints collected.
     *
     * @return the blueprint count
     */
    public int getBlueprints() {
        return blueprints;
    }

    /**
     * Resolves every collection and collision for the current tick.
     *
     * @param player       the player entity
     * @param rewards      blueprints on the board
     * @param bonusRewards power cores on the board
     * @param viruses      static enemies on the board
     * @param enemies      moving enemies on the board
     */
    public void resolve(Player player, List<Reward> rewards,
            List<BonusReward> bonusRewards, List<StaticEnemy> viruses,
            List<MovingEnemy> enemies) {

        if (player == null) {
            return;
        }

        Position position = player.getPosition();
        if (position == null) {
            return;
        }

        checkRewards(position, rewards);
        checkBonusRewards(position, bonusRewards);
        checkViruses(position, viruses);
        checkEnemies(position, enemies);

        if (gameState == GameState.PLAYING && getScore() < 0) {
            gameState = GameState.LOST;
            AudioManager.play(Sound.LOSE);
            AudioManager.stopMusic();
        }
    }

    /**
     * Collects every active blueprint on the player's cell.
     *
     * @param position the player's cell
     * @param rewards  blueprints to check
     */
    private void checkRewards(Position position, List<Reward> rewards) {
        if (rewards == null) {
            return;
        }

        for (Reward reward : rewards) {
            if (reward != null && reward.isActive()
                    && position.equals(reward.getPosition())) {
                handleReward(reward);
            }
        }
    }

    /**
     * Collects every active power core on the player's cell.
     *
     * @param position     the player's cell
     * @param bonusRewards power cores to check
     */
    private void checkBonusRewards(Position position,
            List<BonusReward> bonusRewards) {
        if (bonusRewards == null) {
            return;
        }

        for (BonusReward reward : bonusRewards) {
            if (reward != null && reward.isActive()
                    && position.equals(reward.getPosition())) {
                handleReward(reward);
            }
        }
    }

    /**
     * Triggers every active virus on the player's cell.
     *
     * @param position the player's cell
     * @param viruses  viruses to check
     */
    private void checkViruses(Position position, List<StaticEnemy> viruses) {
        if (viruses == null) {
            return;
        }

        for (StaticEnemy virus : viruses) {
            if (virus != null && virus.isActive()
                    && position.equals(virus.getPosition())) {
                handleEnemy(virus);
            }
        }
    }

    /**
     * Ends the game when a moving enemy shares the player's cell.
     *
     * @param position the player's cell
     * @param enemies  moving enemies to check
     */
    private void checkEnemies(Position position, List<MovingEnemy> enemies) {
        if (enemies == null) {
            return;
        }

        for (MovingEnemy enemy : enemies) {
            if (enemy != null && enemy.hasCaught(position)) {
                handleMovingEnemy(enemy);
            }
        }
    }

    /**
     * Returns the current game state.
     *
     * @return the current game state
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Returns the player's current score.
     *
     * @return the current upgrade point total
     */
    public int getScore() {
        return pointsSystem.getScore();
    }

    /**
     * Checks whether the player has been defeated.
     *
     * @return true if the player's score is below zero
     */
    public boolean isDefeated() {
        return pointsSystem.isDefeated();
    }

    /**
     * Returns the game's stopwatch.
     *
     * @return the timer tracking elapsed game time
     */
    public Timer getGameTimer() {
        return gameTimer;
    }
}
