package game;

import game.JavaFxTestSupport;
import game.audio.AudioManager;
import game.entity.BonusReward;
import game.entity.Player;
import game.map.Position;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for the power-core lifecycle in Game.
 *
 * @author Connor Nguyen
 */
class GamePowerCoreIntegrationTest {

    private Game game;
    private Player player;

    @BeforeAll
    static void initJavaFx() {
        JavaFxTestSupport.init();
        AudioManager.setMuted(true);
    }

    @AfterAll
    static void restoreAudio() {
        AudioManager.setMuted(false);
    }

    @BeforeEach
    void setUp() {
        player = new Player(new Position(0, 0));
        game = new Game(player, null);
        game.GenerateGame();
        game.getGameController().startGame();
    }

    @Test
    void core_doesNotSpawnBeforeMinimumInterval() {
        tick(14);

        assertEquals(0, activeCoreCount());
    }

    @Test
    void core_spawnsWithinMaximumInterval() {
        tick(25);

        assertEquals(1, activeCoreCount());
        assertTrue(activeCore().getTicksLeft() >= 40);
    }

    @Test
    void core_expiresAfterLifetime() {
        tickUntilCoreSpawns();
        BonusReward core = activeCore();

        tick(49);
        assertTrue(core.isActive());
        assertEquals(1, core.getTicksLeft());

        tick(1);

        assertTrue(core.isExpired());
        assertFalse(core.isActive());
        assertEquals(0, activeCoreCount());
    }

    @Test
    void collectingCore_awardsPointsButNotBlueprints() {
        tickUntilCoreSpawns();
        BonusReward core = activeCore();
        tick();

        player.setPosition(core.getPosition());
        game.getGameController().resolve(player, List.of(), game.getBonusRewards(),
                List.of(), List.of());

        assertEquals(core, game.getBonusRewards().get(0));
        assertTrue(core.isCollected());
        assertEquals(20, game.getGameController().getScore());
        assertEquals(0, game.getGameController().getBlueprints());
    }

    @Test
    void newCore_spawnsAfterCollection() {
        tickUntilCoreSpawns();
        BonusReward first = activeCore();
        tick();

        player.setPosition(first.getPosition());
        game.getGameController().resolve(player, List.of(), game.getBonusRewards(),
                List.of(), List.of());

        tick();
        tick(25);

        assertEquals(2, game.getBonusRewards().size());
        assertEquals(1, activeCoreCount());
        assertFalse(first.isActive());
    }

    @Test
    void atMostOneCoreIsActive() {
        for (int i = 0; i < 120; i++) {
            tick();
            assertTrue(activeCoreCount() <= 1);
        }
    }

    private void tickUntilCoreSpawns() {
        for (int i = 0; i < 25 && activeCoreCount() == 0; i++) {
            tick();
        }
        assertEquals(1, activeCoreCount());
    }

    private void tick() {
        game.tickPowerCores();
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            tick();
        }
    }

    private BonusReward activeCore() {
        return game.getBonusRewards().stream()
                .filter(BonusReward::isActive)
                .findFirst()
                .orElse(null);
    }

    private long activeCoreCount() {
        return game.getBonusRewards().stream()
                .filter(BonusReward::isActive)
                .count();
    }
}
