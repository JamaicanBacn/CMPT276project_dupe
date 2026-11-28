package game.map;

import game.JavaFxTestSupport;
import org.junit.jupiter.api.BeforeAll;
import game.ui.Sprites;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Background, Background_Tile, Direction and CellType.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
class BackgroundTest {

    /**
     * Starts the JavaFX toolkit once, because the map classes load images.
     */
    @BeforeAll
    static void startJavaFx() {
        JavaFxTestSupport.init();
    }

    /**
     * Verifies that a background tile stores its position.
     */
    @Test
    void backgroundTile_constructor_storesPosition() {
        Position p = new Position(4, 6);
        Background_Tile tile = new Background_Tile(p, Sprites.FLOOR_PLAIN);

        assertEquals(p, tile.getPosition());
        assertTrue(tile.isActive());
    }

    /**
     * Verifies that a background tile never blocks movement.
     */
    @Test
    void backgroundTile_isBlocking_returnsFalse() {
        assertFalse(new Background_Tile(new Position(0, 0), Sprites.FLOOR_PLAIN).isBlocking());
    }

    /**
     * Verifies that a background of normal size can be created.
     */
    @Test
    void background_constructor_normalSize_doesNotThrow() {
        assertDoesNotThrow(() -> new Background(Sprites.FLOOR_PLAIN, 3, 4));
    }

    /**
     * Verifies that a background with no rows or columns can be created.
     */
    @Test
    void background_constructor_zeroSize_doesNotThrow() {
        assertDoesNotThrow(() -> new Background(Sprites.FLOOR_PLAIN, 0, 0));
    }

    /**
     * Verifies that Direction has exactly the four movement directions.
     */
    @Test
    void direction_values_hasFourDirections() {
        assertEquals(4, Direction.values().length);
        assertEquals(Direction.NORTH, Direction.valueOf("NORTH"));
        assertEquals(Direction.SOUTH, Direction.valueOf("SOUTH"));
        assertEquals(Direction.EAST, Direction.valueOf("EAST"));
        assertEquals(Direction.WEST, Direction.valueOf("WEST"));
    }

    /**
     * Verifies that CellType has exactly floor, start and exit.
     */
    @Test
    void cellType_values_hasThreeTypes() {
        assertEquals(3, CellType.values().length);
        assertEquals(CellType.FLOOR, CellType.valueOf("FLOOR"));
        assertEquals(CellType.START, CellType.valueOf("START"));
        assertEquals(CellType.EXIT, CellType.valueOf("EXIT"));
    }
}