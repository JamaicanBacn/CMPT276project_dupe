package game.map;

import game.JavaFxTestSupport;
import org.junit.jupiter.api.BeforeAll;
import game.ui.Sprites;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Wall.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
class WallTest {

    /**
     * Starts the JavaFX toolkit once, because the map classes load images.
     */
    @BeforeAll
    static void startJavaFx() {
        JavaFxTestSupport.init();
    }

    /**
     * Verifies that a wall stores the position it was created at.
     */
    @Test
    void constructor_storesPosition() {
        Position p = new Position(2, 3);
        Wall wall = new Wall(p, false, Sprites.WALL_STRAIGHT_A);

        assertEquals(p, wall.getPosition());
    }

    /**
     * Verifies that a newly created wall is active.
     */
    @Test
    void constructor_wallStartsActive() {
        assertTrue(new Wall(new Position(0, 0), true, Sprites.WALL_STRAIGHT_A).isActive());
    }

    /**
     * Verifies that a wall created as part of the border reports it.
     */
    @Test
    void isBoundary_borderWall_returnsTrue() {
        Wall wall = new Wall(new Position(0, 0), true, Sprites.WALL_STRAIGHT_A);

        assertTrue(wall.isBoundary());
    }

    /**
     * Verifies that an internal wall does not report itself as a border.
     */
    @Test
    void isBoundary_internalWall_returnsFalse() {
        Wall wall = new Wall(new Position(4, 4), false, Sprites.WALL_STRAIGHT_A);

        assertFalse(wall.isBoundary());
    }

    /**
     * Verifies that walls always block movement, border or not.
     */
    @Test
    void isBlocking_anyWall_returnsTrue() {
        assertTrue(new Wall(new Position(0, 0), true, Sprites.WALL_STRAIGHT_A).isBlocking());
        assertTrue(new Wall(new Position(4, 4), false, Sprites.WALL_STRAIGHT_A).isBlocking());
    }
}