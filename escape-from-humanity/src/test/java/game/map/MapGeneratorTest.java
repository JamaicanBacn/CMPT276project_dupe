package game.map;

import game.JavaFxTestSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for MapGenerator. They check the fixed map layout that
 * the game depends on: size, start, exit, spawns, border and reachability.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
class MapGeneratorTest {

    /**
     * Starts the JavaFX toolkit once, because the map classes load images.
     */
    @BeforeAll
    static void startJavaFx() {
        JavaFxTestSupport.init();
    }

    private GameWorld world;

    /**
     * Generates a fresh world before each test.
     */
    @BeforeEach
    void setUp() {
        world = MapGenerator.generate();
    }

    /**
     * Verifies that a world is produced.
     */
    @Test
    void generate_returnsWorld() {
        assertNotNull(world);
    }

    /**
     * Verifies that the map is 15 rows by 20 columns.
     */
    @Test
    void generate_hasExpectedSize() {
        assertEquals(15, world.getRows());
        assertEquals(20, world.getCols());
    }

    /**
     * Verifies that the start is at the expected cell and has type START.
     */
    @Test
    void generate_startIsStartCell() {
        assertEquals(new Position(1, 0), world.getStart());

        MapStructure s = world.getStructureAt(world.getStart());
        assertTrue(s instanceof Cell);
        assertEquals(CellType.START, ((Cell) s).getType());
    }

    /**
     * Verifies that the exit is at the expected cell and has type EXIT.
     */
    @Test
    void generate_exitIsExitCell() {
        assertEquals(new Position(14, 13), world.getExit());

        MapStructure s = world.getStructureAt(world.getExit());
        assertTrue(s instanceof Cell);
        assertEquals(CellType.EXIT, ((Cell) s).getType());
    }

    /**
     * Verifies that the start and exit cells can be walked on.
     */
    @Test
    void generate_startAndExitAreNotBlocked() {
        assertFalse(world.isBlocked(world.getStart()));
        assertFalse(world.isBlocked(world.getExit()));
    }

    /**
     * Verifies that there are exactly 10 blueprint spawns, the number
     * needed to unlock the exit.
     */
    @Test
    void generate_hasTenBlueprintSpawns() {
        assertEquals(10, world.getBlueprintSpawns().size());
    }

    /**
     * Verifies the number of virus spawns.
     */
    @Test
    void generate_hasFiveVirusSpawns() {
        assertEquals(5, world.getVirusSpawns().size());
    }

    /**
     * Verifies the number of human spawns.
     */
    @Test
    void generate_hasThreeHumanSpawns() {
        assertEquals(3, world.getHumanSpawns().size());
    }

    /**
     * Verifies that every spawn is on a walkable floor cell.
     */
    @Test
    void generate_allSpawnsAreOnWalkableFloor() {
        Set<Position> all = new HashSet<>();
        all.addAll(world.getBlueprintSpawns());
        all.addAll(world.getVirusSpawns());
        all.addAll(world.getHumanSpawns());

        for (Position p : all) {
            MapStructure s = world.getStructureAt(p);

            assertTrue(world.isInBounds(p), p + " is out of bounds");
            assertTrue(s instanceof Cell, p + " is not a cell");
            assertEquals(CellType.FLOOR, ((Cell) s).getType());
            assertFalse(world.isBlocked(p), p + " is blocked");
        }
    }

    /**
     * Verifies that no two spawns share a cell and that none sit on the
     * start or exit.
     */
    @Test
    void generate_spawnsDoNotOverlap() {
        Set<Position> all = new HashSet<>();
        int total = 0;

        for (Position p : world.getBlueprintSpawns()) {
            all.add(p);
            total++;
        }
        for (Position p : world.getVirusSpawns()) {
            all.add(p);
            total++;
        }
        for (Position p : world.getHumanSpawns()) {
            all.add(p);
            total++;
        }

        assertEquals(total, all.size());
        assertFalse(all.contains(world.getStart()));
        assertFalse(all.contains(world.getExit()));
    }

    /**
     * Verifies that every border cell is a boundary wall, except the
     * start and exit openings.
     */
    @Test
    void generate_borderIsBoundaryWallsExceptStartAndExit() {
        for (int r = 0; r < world.getRows(); r++) {
            for (int c = 0; c < world.getCols(); c++) {
                boolean border = r == 0 || r == world.getRows() - 1
                        || c == 0 || c == world.getCols() - 1;
                if (!border) {
                    continue;
                }

                Position p = new Position(r, c);
                MapStructure s = world.getStructureAt(p);

                if (p.equals(world.getStart()) || p.equals(world.getExit())) {
                    assertTrue(s instanceof Cell, p + " should be an opening");
                } else {
                    assertTrue(s instanceof Wall, p + " should be a wall");
                    assertTrue(((Wall) s).isBoundary(), p + " should be a boundary wall");
                }
            }
        }
    }

    /**
     * Verifies that walls inside the board are not marked as boundary.
     */
    @Test
    void generate_interiorWallsAreNotBoundary() {
        for (int r = 1; r < world.getRows() - 1; r++) {
            for (int c = 1; c < world.getCols() - 1; c++) {
                MapStructure s = world.getStructureAt(new Position(r, c));

                if (s instanceof Wall) {
                    assertFalse(((Wall) s).isBoundary());
                }
            }
        }
    }

    /**
     * Verifies that the board contains barriers and that they block movement.
     */
    @Test
    void generate_containsBlockingBarriers() {
        int barriers = 0;

        for (MapStructure s : world.getAllStructures()) {
            if (s instanceof Barrier) {
                barriers++;
                assertTrue(world.isBlocked(s.getPosition()));
            }
        }

        assertTrue(barriers > 0);
    }

    /**
     * Verifies that every structure knows its own grid position.
     */
    @Test
    void generate_structurePositionsMatchGridIndexes() {
        for (int r = 0; r < world.getRows(); r++) {
            for (int c = 0; c < world.getCols(); c++) {
                Position p = new Position(r, c);

                assertEquals(p, world.getStructureAt(p).getPosition());
            }
        }
    }

    /**
     * Verifies that the exit, every blueprint and every human spawn can be
     * reached from the start, so the game can be won.
     */
    @Test
    void generate_startCanReachExitAndAllSpawns() {
        Set<Position> reachable = reachableFromStart();

        assertTrue(reachable.contains(world.getExit()), "exit is unreachable");
        for (Position p : world.getBlueprintSpawns()) {
            assertTrue(reachable.contains(p), "blueprint unreachable at " + p);
        }
        for (Position p : world.getHumanSpawns()) {
            assertTrue(reachable.contains(p), "human unreachable at " + p);
        }
    }

    /**
     * Verifies that each call builds a new, independent world.
     */
    @Test
    void generate_calledTwice_returnsDifferentWorldsWithSameLayout() {
        GameWorld other = MapGenerator.generate();

        assertNotSame(world, other);
        assertNotSame(world.getStructureAt(new Position(1, 1)),
                other.getStructureAt(new Position(1, 1)));
        assertEquals(world.getStart(), other.getStart());
        assertEquals(world.getExit(), other.getExit());
    }

    /**
     * Finds every cell the player can walk to from the start (breadth-first).
     *
     * @return the set of reachable positions
     */
    private Set<Position> reachableFromStart() {
        Set<Position> seen = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();

        seen.add(world.getStart());
        queue.add(world.getStart());

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            for (Direction d : Direction.values()) {
                Position next = world.step(current, d);

                if (!world.isBlocked(next) && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return seen;
    }
}