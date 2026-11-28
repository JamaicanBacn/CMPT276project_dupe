package game.map;

import game.JavaFxTestSupport;
import org.junit.jupiter.api.BeforeAll;
import game.ui.Sprites;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for GameWorld, using a small hand-built 3 x 4 board:
 *
 * <pre>
 * row 0:  W W W W
 * row 1:  S . B E
 * row 2:  W W W W
 * </pre>
 *
 * @author Bhuvanesh Hari Kosaraju
 */
class GameWorldTest {

    /**
     * Starts the JavaFX toolkit once, because the map classes load images.
     */
    @BeforeAll
    static void startJavaFx() {
        JavaFxTestSupport.init();
    }

    private static final int ROWS = 3;
    private static final int COLS = 4;

    private MapStructure[][] grid;
    private Position start;
    private Position exit;
    private List<Position> blueprintSpawns;
    private List<Position> virusSpawns;
    private List<Position> humanSpawns;
    private GameWorld world;

    /**
     * Builds a fresh board and world before each test.
     */
    @BeforeEach
    void setUp() {
        grid = new MapStructure[ROWS][COLS];

        for (int c = 0; c < COLS; c++) {
            grid[0][c] = new Wall(new Position(0, c), true, Sprites.WALL_STRAIGHT_A);
            grid[2][c] = new Wall(new Position(2, c), true, Sprites.WALL_STRAIGHT_A);
        }

        start = new Position(1, 0);
        exit = new Position(1, 3);
        grid[1][0] = new Cell(start, CellType.START, Sprites.FLOOR_PLAIN);
        grid[1][1] = new Cell(new Position(1, 1), CellType.FLOOR, Sprites.FLOOR_PLAIN);
        grid[1][2] = new Barrier(new Position(1, 2), Sprites.RACK_DAMAGED);
        grid[1][3] = new Cell(exit, CellType.EXIT, Sprites.FLOOR_PLAIN);

        // Different sizes so the getter tests can tell the lists apart.
        blueprintSpawns = List.of(new Position(1, 1));
        virusSpawns = List.of(new Position(1, 1), new Position(1, 3));
        humanSpawns = List.of();

        world = new GameWorld(grid, start, exit, blueprintSpawns, virusSpawns, humanSpawns);
    }

    /**
     * Verifies the row and column counts match the grid.
     */
    @Test
    void getRowsAndCols_returnGridDimensions() {
        assertEquals(ROWS, world.getRows());
        assertEquals(COLS, world.getCols());
    }

    /**
     * Verifies that all four corners and the middle are inside the board.
     */
    @Test
    void isInBounds_insidePositions_returnsTrue() {
        assertTrue(world.isInBounds(new Position(0, 0)));
        assertTrue(world.isInBounds(new Position(0, COLS - 1)));
        assertTrue(world.isInBounds(new Position(ROWS - 1, 0)));
        assertTrue(world.isInBounds(new Position(ROWS - 1, COLS - 1)));
        assertTrue(world.isInBounds(new Position(1, 1)));
    }

    /**
     * Verifies that positions just past each edge are outside the board.
     */
    @Test
    void isInBounds_outsidePositions_returnsFalse() {
        assertFalse(world.isInBounds(new Position(-1, 0)));
        assertFalse(world.isInBounds(new Position(ROWS, 0)));
        assertFalse(world.isInBounds(new Position(0, -1)));
        assertFalse(world.isInBounds(new Position(0, COLS)));
    }

    /**
     * Verifies that a position inside the board returns the stored structure.
     */
    @Test
    void getStructureAt_inBounds_returnsStructure() {
        assertSame(grid[0][0], world.getStructureAt(new Position(0, 0)));
        assertSame(grid[1][2], world.getStructureAt(new Position(1, 2)));
    }

    /**
     * Verifies that a position outside the board returns null.
     */
    @Test
    void getStructureAt_outOfBounds_returnsNull() {
        assertNull(world.getStructureAt(new Position(-1, 0)));
        assertNull(world.getStructureAt(new Position(1, COLS)));
    }

    /**
     * Verifies that floor, start and exit cells are not blocked.
     */
    @Test
    void isBlocked_walkableCells_returnsFalse() {
        assertFalse(world.isBlocked(start));
        assertFalse(world.isBlocked(new Position(1, 1)));
        assertFalse(world.isBlocked(exit));
    }

    /**
     * Verifies that walls and barriers are blocked.
     */
    @Test
    void isBlocked_wallAndBarrier_returnsTrue() {
        assertTrue(world.isBlocked(new Position(0, 1)));
        assertTrue(world.isBlocked(new Position(1, 2)));
    }

    /**
     * Verifies that positions outside the board are treated as blocked.
     */
    @Test
    void isBlocked_outOfBounds_returnsTrue() {
        assertTrue(world.isBlocked(new Position(-1, 0)));
        assertTrue(world.isBlocked(new Position(ROWS, 0)));
        assertTrue(world.isBlocked(new Position(1, -1)));
        assertTrue(world.isBlocked(new Position(1, COLS)));
    }

    /**
     * Verifies that only the exit position is reported as the exit.
     */
    @Test
    void isExit_exitAndOtherPosition() {
        assertTrue(world.isExit(exit));
        assertFalse(world.isExit(start));
        assertFalse(world.isExit(new Position(1, 1)));
    }

    /**
     * Verifies that each direction moves one cell the right way.
     */
    @Test
    void step_eachDirection_movesOneCell() {
        Position p = new Position(1, 1);

        assertEquals(new Position(0, 1), world.step(p, Direction.NORTH));
        assertEquals(new Position(2, 1), world.step(p, Direction.SOUTH));
        assertEquals(new Position(1, 2), world.step(p, Direction.EAST));
        assertEquals(new Position(1, 0), world.step(p, Direction.WEST));
    }

    /**
     * Verifies that step does not check bounds, so it can leave the board.
     */
    @Test
    void step_fromEdge_canReturnOutOfBoundsPosition() {
        Position next = world.step(new Position(0, 0), Direction.NORTH);

        assertEquals(new Position(-1, 0), next);
        assertTrue(world.isBlocked(next));
    }

    /**
     * Verifies that stepping does not change the original position.
     */
    @Test
    void step_doesNotModifyOriginalPosition() {
        Position p = new Position(1, 1);
        world.step(p, Direction.EAST);

        assertEquals(new Position(1, 1), p);
    }

    /**
     * Verifies that the constructor links each cell to its four neighbours.
     */
    @Test
    void constructor_linksNeighboursOfInteriorCell() {
        Cell cell = (Cell) grid[1][1];

        assertSame(grid[0][1], cell.getNeighbour(Direction.NORTH));
        assertSame(grid[1][2], cell.getNeighbour(Direction.EAST));
        assertSame(grid[2][1], cell.getNeighbour(Direction.SOUTH));
        assertSame(grid[1][0], cell.getNeighbour(Direction.WEST));
    }

    /**
     * Verifies that a cell on the board edge has a null neighbour past the edge.
     */
    @Test
    void constructor_edgeCellHasNullNeighbourOffBoard() {
        Cell startCell = (Cell) grid[1][0];
        Cell exitCell = (Cell) grid[1][3];

        assertNull(startCell.getNeighbour(Direction.WEST));
        assertNull(exitCell.getNeighbour(Direction.EAST));
    }

    /**
     * Verifies that every structure is returned, row by row.
     */
    @Test
    void getAllStructures_returnsEveryStructureRowByRow() {
        List<MapStructure> all = world.getAllStructures();

        assertEquals(ROWS * COLS, all.size());
        assertSame(grid[0][0], all.get(0));
        assertSame(grid[1][0], all.get(COLS));
        assertSame(grid[2][3], all.get(all.size() - 1));
    }

    /**
     * Verifies that the start and exit getters return the given positions.
     */
    @Test
    void getStartAndExit_returnGivenPositions() {
        assertEquals(start, world.getStart());
        assertEquals(exit, world.getExit());
    }

    /**
     * Verifies that the spawn getters return the lists given to the constructor.
     */
    @Test
    void spawnGetters_returnGivenLists() {
        assertSame(blueprintSpawns, world.getBlueprintSpawns());
        assertSame(virusSpawns, world.getVirusSpawns());
        assertSame(humanSpawns, world.getHumanSpawns());
    }
}