package game.map;

import game.JavaFxTestSupport;
import org.junit.jupiter.api.BeforeAll;
import game.ui.Sprites;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for Cell.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
class CellTest {

    /**
     * Starts the JavaFX toolkit once, because the map classes load images.
     */
    @BeforeAll
    static void startJavaFx() {
        JavaFxTestSupport.init();
    }

    private Cell cell;
    private Wall north;
    private Barrier east;
    private Cell south;
    private Wall west;

    /**
     * Creates a floor cell and four distinct neighbours before each test.
     */
    @BeforeEach
    void setUp() {
        cell = new Cell(new Position(2, 2), CellType.FLOOR, Sprites.FLOOR_PLAIN);
        north = new Wall(new Position(1, 2), false, Sprites.WALL_STRAIGHT_A);
        east = new Barrier(new Position(2, 3), Sprites.RACK_DAMAGED);
        south = new Cell(new Position(3, 2), CellType.FLOOR, Sprites.FLOOR_PLAIN);
        west = new Wall(new Position(2, 1), false, Sprites.WALL_STRAIGHT_A);
    }

    /**
     * Verifies that the constructor stores the position and cell type.
     */
    @Test
    void constructor_storesPositionAndType() {
        Cell start = new Cell(new Position(1, 0), CellType.START, Sprites.FLOOR_PLAIN);

        assertEquals(new Position(1, 0), start.getPosition());
        assertEquals(CellType.START, start.getType());
    }

    /**
     * Verifies that each cell type is reported back unchanged.
     */
    @Test
    void getType_eachType_returnsGivenType() {
        for (CellType type : CellType.values()) {
            Cell c = new Cell(new Position(0, 0), type, Sprites.FLOOR_PLAIN);

            assertEquals(type, c.getType());
        }
    }

    /**
     * Verifies that a cell never blocks movement.
     */
    @Test
    void isBlocking_cell_returnsFalse() {
        assertFalse(cell.isBlocking());
    }

    /**
     * Verifies that a cell has no neighbours before they are linked.
     */
    @Test
    void getNeighbour_beforeLinking_returnsNull() {
        for (Direction d : Direction.values()) {
            assertNull(cell.getNeighbour(d));
        }
    }

    /**
     * Verifies that each neighbour is returned for its own direction.
     */
    @Test
    void getNeighbour_afterLinking_returnsMatchingNeighbour() {
        cell.setNeighbours(north, east, south, west);

        assertSame(north, cell.getNeighbour(Direction.NORTH));
        assertSame(east, cell.getNeighbour(Direction.EAST));
        assertSame(south, cell.getNeighbour(Direction.SOUTH));
        assertSame(west, cell.getNeighbour(Direction.WEST));
    }

    /**
     * Verifies that a missing neighbour (board edge) is stored as null.
     */
    @Test
    void setNeighbours_nullNeighbour_returnsNullForThatDirection() {
        cell.setNeighbours(null, east, south, null);

        assertNull(cell.getNeighbour(Direction.NORTH));
        assertSame(east, cell.getNeighbour(Direction.EAST));
        assertSame(south, cell.getNeighbour(Direction.SOUTH));
        assertNull(cell.getNeighbour(Direction.WEST));
    }

    /**
     * Verifies that linking again replaces the previous neighbours.
     */
    @Test
    void setNeighbours_calledTwice_replacesNeighbours() {
        cell.setNeighbours(north, east, south, west);
        cell.setNeighbours(west, south, east, north);

        assertSame(west, cell.getNeighbour(Direction.NORTH));
        assertSame(south, cell.getNeighbour(Direction.EAST));
        assertSame(east, cell.getNeighbour(Direction.SOUTH));
        assertSame(north, cell.getNeighbour(Direction.WEST));
    }
}