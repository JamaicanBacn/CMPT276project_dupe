package game.engine;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import game.JavaFxTestSupport;
import game.entity.*;
import game.map.Position;

/**
 * Tests the resolve functionality in GameController.
 * Verifies reward collection, enemy interactions, and
 * game state changes based on the player's position.
 *
 * @author Sarah Zeng
 */
class GameControllerResolveTest {

    private GameController controller;
    private Player player;

    @BeforeEach
    void setUp() {
        JavaFxTestSupport.init();
        controller = new GameController();
        player = new Player(new Position(0, 0));
        controller.startGame();
    }

    /**
     * Tests that resolve ignores a null player.
     */
    @Test
    void testResolveNullPlayer() {
        controller.resolve(null, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that resolve ignores a player with a null position.
     */
    @Test
    void testResolveNullPosition() {
        controller.resolve(new Player(null), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that player lost when it has negative score
     */
    @Test
    void testResolveLost() {
        StaticEnemy virus = new StaticEnemy(new Position(0, 0), 10);

        List<StaticEnemy> viruses = new ArrayList<>();
        viruses.add(virus);
        controller.resolve(player, new ArrayList<>(), new ArrayList<>(), viruses, new ArrayList<>());

        assertEquals(controller.getGameState(), GameState.LOST);
    }

    /**
     * Tests that player does not lose when it has negative score but game is not
     * playing
     */
    @Test
    void testResolveLostWithGameNotPlaying() {
        StaticEnemy virus = new StaticEnemy(new Position(0, 0), 10);

        List<StaticEnemy> viruses = new ArrayList<>();
        viruses.add(virus);

        controller.pauseGame();
        controller.resolve(player, new ArrayList<>(), new ArrayList<>(), viruses, new ArrayList<>());

        assertEquals(controller.getGameState(), GameState.PAUSED);
    }

    /**
     * Tests that a regular reward at the player's position is collected.
     */
    @Test
    void testResolveRegularReward() {
        Reward reward = new Reward(new Position(0, 0), 5);

        List<Reward> rewards = new ArrayList<>();
        rewards.add(reward);

        controller.resolve(player, rewards, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        assertEquals(5, controller.getScore());
        assertEquals(1, controller.getBlueprints());
        assertTrue(reward.isCollected());
    }

    /**
     * Tests that null regular rewards are ignored.
     */
    @Test
    void testResolveNullRewards() {

        List<Reward> rewards = new ArrayList<>();
        rewards.add(null);

        controller.resolve(player, rewards, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that inactive regular rewards are ignored.
     */
    @Test
    void testResolveInactiveRewards() {
        Reward reward = new Reward(new Position(0, 0), 5);
        reward.delete();

        List<Reward> rewards = new ArrayList<>();
        rewards.add(reward);

        controller.resolve(player, rewards, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that regular rewards at another position are ignored.
     */
    @Test
    void testResolveRewardDifferentPosition() {
        Reward reward = new Reward(new Position(1, 1), 5);

        List<Reward> rewards = new ArrayList<>();
        rewards.add(reward);

        controller.resolve(player, rewards, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that a null regular reward list is handled safely.
     */
    @Test
    void testResolveNullRewardList() {
        controller.resolve(player, null, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that a bonus reward at the player's position is collected.
     */
    @Test
    void testResolveBonusReward() {
        BonusReward bonusReward = new BonusReward(new Position(0, 0), 5, 10);

        List<BonusReward> bonusRewards = new ArrayList<>();
        bonusRewards.add(bonusReward);

        controller.resolve(player, new ArrayList<>(), bonusRewards,
                new ArrayList<>(), new ArrayList<>());

        assertEquals(5, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that null bonus rewards are ignored.
     */
    @Test
    void testResolveNullBonusRewards() {

        List<BonusReward> bonusRewards = new ArrayList<>();
        bonusRewards.add(null);

        controller.resolve(player, new ArrayList<>(), bonusRewards,
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that inactive bonus rewards are ignored.
     */
    @Test
    void testResolveInactiveBonusRewards() {
        BonusReward bonusReward = new BonusReward(new Position(0, 0), 5, 10);
        bonusReward.delete();

        List<BonusReward> bonusRewards = new ArrayList<>();
        bonusRewards.add(bonusReward);

        controller.resolve(player, new ArrayList<>(), bonusRewards,
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that bonus rewards at another position are ignored.
     */
    @Test
    void testResolveBonusRewardDifferentPosition() {
        BonusReward bonusReward = new BonusReward(new Position(1, 1), 5, 10);

        List<BonusReward> bonusRewards = new ArrayList<>();
        bonusRewards.add(bonusReward);

        controller.resolve(player, new ArrayList<>(), bonusRewards,
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that a null bonus reward list is handled safely.
     */
    @Test
    void testResolveNullBonusRewardList() {
        controller.resolve(player, new ArrayList<>(), null,
                new ArrayList<>(), new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(0, controller.getBlueprints());
    }

    /**
     * Tests that a static enemy at the player's position reduces the score.
     */
    @Test
    void testResolveStaticEnemy() {
        StaticEnemy virus = new StaticEnemy(new Position(0, 0), 10);

        List<StaticEnemy> viruses = new ArrayList<>();
        viruses.add(virus);

        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                viruses, new ArrayList<>());

        assertEquals(-10, controller.getScore());
        assertEquals(GameState.LOST, controller.getGameState());
    }

    /**
     * Tests that null static enemies are ignored.
     */
    @Test
    void testResolveNullStaticEnemy() {
        List<StaticEnemy> viruses = new ArrayList<>();
        viruses.add(null);

        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                viruses, new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that inactive static enemies are ignored.
     */
    @Test
    void testResolveInactiveStaticEnemy() {
        StaticEnemy virus = new StaticEnemy(new Position(0, 0), 10);
        virus.delete();

        List<StaticEnemy> viruses = new ArrayList<>();
        viruses.add(virus);

        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                viruses, new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that static enemies at another position are ignored.
     */
    @Test
    void testResolveStaticEnemyDifferentPosition() {
        StaticEnemy virus = new StaticEnemy(new Position(1, 1), 10);

        List<StaticEnemy> viruses = new ArrayList<>();
        viruses.add(virus);

        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                viruses, new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that a null static enemy list is handled safely.
     */
    @Test
    void testResolveNullStaticEnemyList() {
        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                null, new ArrayList<>());

        assertEquals(0, controller.getScore());
        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that the game is lost when a moving enemy catches the player.
     */
    @Test
    void testResolveMovingEnemy() {
        MovingEnemy enemy = new MovingEnemy(new Position(0, 0), EnemyType.ENEMY_1);

        List<MovingEnemy> enemies = new ArrayList<>();
        enemies.add(enemy);

        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), enemies);

        assertEquals(GameState.LOST, controller.getGameState());
    }

    /**
     * Tests that null moving enemies are ignored.
     */
    @Test
    void testResolveNullMovingEnemy() {
        List<MovingEnemy> enemies = new ArrayList<>();
        enemies.add(null);

        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), enemies);

        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that moving enemies that have not caught the player are ignored.
     */
    @Test
    void testResolveMovingEnemyNotCaught() {
        MovingEnemy enemy = new MovingEnemy(new Position(5, 5), EnemyType.ENEMY_1);

        List<MovingEnemy> enemies = new ArrayList<>();
        enemies.add(enemy);

        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), enemies);

        assertEquals(GameState.PLAYING, controller.getGameState());
    }

    /**
     * Tests that a null moving enemy list is handled safely.
     */
    @Test
    void testResolveNullMovingEnemyList() {
        controller.resolve(player, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), null);

        assertEquals(GameState.PLAYING, controller.getGameState());
    }
}
