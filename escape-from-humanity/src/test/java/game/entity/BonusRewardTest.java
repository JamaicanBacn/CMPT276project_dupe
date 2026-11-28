package game.entity;

import game.JavaFxTestSupport;
import game.map.Position;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for BonusReward.
 *
 * @author Connor Nguyen
 */
class BonusRewardTest {

    private BonusReward core;

    @BeforeAll
    static void initJavaFx() {
        JavaFxTestSupport.init();
    }

    @BeforeEach
    void setUp() {
        core = new BonusReward(new Position(3, 3), 20, 3);
    }

    @Test
    void newCore_hasValueLifetimeAndIsActive() {
        assertEquals(20, core.getValue());
        assertEquals(3, core.getTicksLeft());
        assertTrue(core.isActive());
        assertFalse(core.isExpired());
    }

    @Test
    void tick_decrementsLifetime() {
        core.tick();

        assertEquals(2, core.getTicksLeft());
        assertTrue(core.isActive());
        assertFalse(core.isExpired());
    }

    @Test
    void tick_lastTick_expiresAndRemovesCore() {
        core.tick();
        core.tick();
        core.tick();

        assertEquals(0, core.getTicksLeft());
        assertTrue(core.isExpired());
        assertFalse(core.isActive());
    }

    @Test
    void tick_afterExpiry_doesNothing() {
        core.tick();
        core.tick();
        core.tick();
        core.tick();

        assertEquals(0, core.getTicksLeft());
        assertTrue(core.isExpired());
    }

    @Test
    void zeroLifespan_isExpiredImmediately() {
        BonusReward expired = new BonusReward(new Position(0, 0), 20, 0);

        assertTrue(expired.isExpired());
        assertEquals(0, expired.getTicksLeft());
    }

    @Test
    void interact_collectsCore() {
        core.interact();

        assertTrue(core.isCollected());
        assertFalse(core.isActive());
        assertFalse(core.isCollide());
    }
}
