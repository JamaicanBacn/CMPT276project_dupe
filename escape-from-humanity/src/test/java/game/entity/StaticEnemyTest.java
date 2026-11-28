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
 * Unit tests for StaticEnemy.
 *
 * @author Connor Nguyen
 */
class StaticEnemyTest {

    private StaticEnemy virus;

    @BeforeAll
    static void initJavaFx() {
        JavaFxTestSupport.init();
    }

    @BeforeEach
    void setUp() {
        virus = new StaticEnemy(new Position(2, 2), 10);
    }

    @Test
    void newVirus_hasDeductionAndCollides() {
        assertEquals(10, virus.getDeductPoint());
        assertTrue(virus.isActive());
        assertTrue(virus.isCollide());
    }

    @Test
    void reducePoint_lowersDeduction() {
        virus.reducePoint(4);

        assertEquals(6, virus.getDeductPoint());
    }

    @Test
    void reducePoint_neverGoesBelowZero() {
        virus.reducePoint(25);

        assertEquals(0, virus.getDeductPoint());
    }

    @Test
    void interact_removesVirus() {
        virus.interact();

        assertFalse(virus.isActive());
        assertFalse(virus.isCollide());
    }
}
