package game.map;

import game.JavaFxTestSupport;
import org.junit.jupiter.api.BeforeAll;
import game.ui.Sprites;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Barrier.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
class BarrierTest {

    /**
     * Starts the JavaFX toolkit once, because the map classes load images.
     */
    @BeforeAll
    static void startJavaFx() {
        JavaFxTestSupport.init();
    }

    /**
     * Verifies that a barrier stores the position it was created at.
     */
    @Test
    void constructor_storesPosition() {
        Position p = new Position(3, 5);
        Barrier barrier = new Barrier(p, Sprites.RACK_DAMAGED);

        assertEquals(p, barrier.getPosition());
    }

    /**
     * Verifies that a newly created barrier is active.
     */
    @Test
    void constructor_barrierStartsActive() {
        assertTrue(new Barrier(new Position(1, 1), Sprites.RACK_DAMAGED).isActive());
    }

    /**
     * Verifies that a barrier blocks movement.
     */
    @Test
    void isBlocking_barrier_returnsTrue() {
        assertTrue(new Barrier(new Position(1, 1), Sprites.RACK_DAMAGED).isBlocking());
    }
}