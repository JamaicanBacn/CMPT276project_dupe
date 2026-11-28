package game.map;

import java.util.ArrayList;
import java.util.List;

/**
 * The game board: a 2D grid of map structures plus the start, exit and
 * spawn positions read from the map. It holds terrain only. The game
 * creates the player, rewards and enemies from the spawn positions.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public class GameWorld {

    /** The board, indexed [row][col]. */
    private final MapStructure[][] grid;

    /** Position of the start cell. */
    private final Position start;

    /** Position of the exit cell. */
    private final Position exit;

    /** Where regular rewards (blueprints) begin. */
    private final List<Position> blueprintSpawns;

    /** Where viruses are placed. */
    private final List<Position> virusSpawns;

    /** Where moving enemies (humans) begin. */
    private final List<Position> humanSpawns;

    /**
     * Creates a world and links each cell to its neighbours.
     *
     * @param grid            the structures, indexed [row][col]
     * @param start           the start cell position
     * @param exit            the exit cell position
     * @param blueprintSpawns initial blueprint positions
     * @param virusSpawns     initial virus positions
     * @param humanSpawns     initial human positions
     */
    public GameWorld(MapStructure[][] grid, Position start, Position exit,
            List<Position> blueprintSpawns, List<Position> virusSpawns,
            List<Position> humanSpawns) {
        this.grid = grid;
        this.start = start;
        this.exit = exit;
        this.blueprintSpawns = blueprintSpawns;
        this.virusSpawns = virusSpawns;
        this.humanSpawns = humanSpawns;
        linkNeighbours();
    }

    /** Gives every cell references to the structures around it. */
    private void linkNeighbours() {
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) {
                if (grid[r][c] instanceof Cell) {
                    Cell cell = (Cell) grid[r][c];
                    cell.setNeighbours(
                            getStructureAt(new Position(r - 1, c)),
                            getStructureAt(new Position(r, c + 1)),
                            getStructureAt(new Position(r + 1, c)),
                            getStructureAt(new Position(r, c - 1)));
                }
            }
        }
    }

    /**
     * Returns the number of rows.
     *
     * @return number of rows
     */
    public int getRows() {
        return grid.length;
    }

    /**
     * Returns the number of columns.
     *
     * @return number of columns
     */
    public int getCols() {
        return grid[0].length;
    }

    /**
     * Checks whether a position lies on the board.
     *
     * @param p position to test
     * @return true if inside the grid
     */
    public boolean isInBounds(Position p) {
        return p.row() >= 0 && p.row() < getRows()
                && p.col() >= 0 && p.col() < getCols();
    }

    /**
     * Returns the structure at a position.
     *
     * @param p position to look up
     * @return the structure, or null if out of bounds
     */
    public MapStructure getStructureAt(Position p) {
        return isInBounds(p) ? grid[p.row()][p.col()] : null;
    }

    /**
     * Tells whether movement into a position is blocked.
     *
     * @param p position to test
     * @return true if out of bounds, or a wall or barrier is there
     */
    public boolean isBlocked(Position p) {
        MapStructure s = getStructureAt(p);
        return s == null || s.isBlocking();
    }

    public boolean isExit(Position p) {
        return p.equals(exit);
    }

    /**
     * Returns the position one step from another in a direction.
     *
     * @param p         starting position
     * @param direction direction to step
     * @return the neighbouring position (it may be outside the board)
     */
    public Position step(Position p, Direction direction) {
        switch (direction) {
            case NORTH:
                return new Position(p.row() - 1, p.col());
            case SOUTH:
                return new Position(p.row() + 1, p.col());
            case EAST:
                return new Position(p.row(), p.col() + 1);
            case WEST:
                return new Position(p.row(), p.col() - 1);
            default:
                return p;
        }
    }

    /**
     * Returns every structure on the board as a flat list, for rendering.
     *
     * @return all map structures, row by row
     */
    public List<MapStructure> getAllStructures() {
        List<MapStructure> all = new ArrayList<>();
        for (MapStructure[] row : grid) {
            for (MapStructure s : row) {
                all.add(s);
            }
        }
        return all;
    }

    /**
     * Returns the start cell position.
     *
     * @return the start position
     */
    public Position getStart() {
        return start;
    }

    /**
     * Returns the exit cell position.
     *
     * @return the exit position
     */
    public Position getExit() {
        return exit;
    }

    /**
     * Returns where blueprints begin.
     *
     * @return initial blueprint positions
     */
    public List<Position> getBlueprintSpawns() {
        return blueprintSpawns;
    }

    /**
     * Returns where viruses are placed.
     *
     * @return initial virus positions
     */
    public List<Position> getVirusSpawns() {
        return virusSpawns;
    }

    /**
     * Returns where humans begin.
     *
     * @return initial human positions
     */
    public List<Position> getHumanSpawns() {
        return humanSpawns;
    }
}