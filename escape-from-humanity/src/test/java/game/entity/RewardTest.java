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
 * Unit tests for Reward.
 *
 * @author Connor Nguyen
 */
class RewardTest {

    private Reward reward;

    @BeforeAll
    static void initJavaFx() {
        JavaFxTestSupport.init();
    }

    @BeforeEach
    void setUp() {
        reward = new Reward(new Position(1, 1), 10);
    }

    @Test
    void newReward_isActiveAndCollides() {
        assertTrue(reward.isActive());
        assertFalse(reward.isCollected());
        assertTrue(reward.isCollide());
    }

    @Test
    void collect_marksCollectedAndInactive() {
        reward.collect();

        assertTrue(reward.isCollected());
        assertFalse(reward.isActive());
    }

    @Test
    void interact_collectsReward() {
        reward.interact();

        assertTrue(reward.isCollected());
        assertFalse(reward.isCollide());
    }

    @Test
    void reducePoint_lowersValue() {
        reward.reducePoint(3);

        assertEquals(7, reward.getValue());
    }

    @Test
    void reducePoint_neverGoesBelowZero() {
        reward.reducePoint(25);

        assertEquals(0, reward.getValue());
    }
}
