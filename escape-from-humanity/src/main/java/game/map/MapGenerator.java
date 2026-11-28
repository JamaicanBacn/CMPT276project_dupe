
package game.map;

import java.util.ArrayList;
import java.util.List;
import game.ui.Sprites;

/**
 * Generates the fixed game map for Escape From Humanity.
 *
 * The map is represented using a two-dimensional character array.
 * Each character represents a different map structure or spawn location.
 * The generator converts these characters into MapStructure objects
 * and stores the positions where rewards and enemies should spawn.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public class MapGenerator {

    /**
     * Number of rows in the game map.
     */
    private static final int ROWS = 15;

    /**
     * Number of columns in the game map.
     */
    private static final int COLS = 20;

    /**
     * Fixed layout of the game map.
     *
     * # = Wall
     * B = Barrier (server rack)
     * S = Player starting position
     * E = Exit
     * R = Blueprint reward spawn
     * V = Virus spawn
     * H = Human spawn
     * . = Empty floor
     *
     * The outer boundary is made of walls to prevent the player
     * and enemies from leaving the playable area.
     */
    private static final String[] MAP = {
            "####################",
            "S...............B.H#",
            "#.B.B.B.B.B.B.B....#",
            "#.BRB.B.BRB.B.B.B..#",
            "#..RBVB...BB..B..RV#",
            "#........H...R.B...#",
            "#BBBB..BB.BVB......#",
            "#.........B...B.BB.#",
            "#....BB.B.B........#",
            "#.B.B....B..B.B.B..#",
            "#.B.B.BBB.BRBVB.B..#",
            "#R.R..B.B.B...BRBRV#",
            "#...B.B...B........#",
            "#................H.#",
            "#############E######"
    };

    /**
     * Generates the game world using the predefined map layout.
     *
     * Each character in the map is converted into the appropriate
     * MapStructure object. Spawn positions for blueprints, viruses,
     * and humans are stored separately so that Game can create
     * the corresponding game entities later.
     *
     * @return a GameWorld containing the generated map and spawn positions
     */
    public static GameWorld generate() {

        // Create the grid that will store every map structure.
        MapStructure[][] grid = new MapStructure[ROWS][COLS];

        // Store the player's starting position and the exit position.
        Position start = null;
        Position exit = null;

        // Store locations where rewards and enemies will be created.
        List<Position> blueprintSpawns = new ArrayList<>();
        List<Position> virusSpawns = new ArrayList<>();
        List<Position> humanSpawns = new ArrayList<>();

        // Go through every row and column in the predefined map.
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {

                // Create a Position for the current grid location.
                Position position = new Position(row, col);

                // Read the character representing this location.
                char tile = MAP[row].charAt(col);

                // Create the appropriate structure based on the map character.
                switch (tile) {

                    case '#':
                        // Identify whether this wall is part of the outer boundary.
                        boolean boundary = row == 0 || row == ROWS - 1
                                || col == 0 || col == COLS - 1;

                        grid[row][col] = new Wall(position, boundary, Sprites.WALL_STRAIGHT_A);
                        break;

                    case 'B':
                        // Create a blocking server rack.
                        grid[row][col] = new Barrier(position, Sprites.RACK_DAMAGED);
                        break;

                    case 'S':
                        // Create the player's starting cell.
                        grid[row][col] = new Cell(position, CellType.START, Sprites.FLOOR_PLAIN);
                        start = position;
                        break;

                    case 'E':
                        // Create the exit cell.
                        grid[row][col] = new Cell(position, CellType.EXIT, Sprites.FLOOR_PLAIN);
                        exit = position;
                        break;

                    case 'R':
                        // Create a floor cell and record the blueprint spawn location.
                        grid[row][col] = new Cell(position, CellType.FLOOR, Sprites.FLOOR_PLAIN);
                        blueprintSpawns.add(position);
                        break;

                    case 'V':
                        // Create a floor cell and record the virus spawn location.
                        grid[row][col] = new Cell(position, CellType.FLOOR, Sprites.FLOOR_PLAIN);
                        virusSpawns.add(position);
                        break;

                    case 'H':
                        // Create a floor cell and record the human spawn location.
                        grid[row][col] = new Cell(position, CellType.FLOOR, Sprites.FLOOR_PLAIN);
                        humanSpawns.add(position);
                        break;

                    case '.':
                        // Create a regular walkable floor cell.
                        grid[row][col] = new Cell(position, CellType.FLOOR, Sprites.FLOOR_PLAIN);
                        break;

                    default:
                        // Reject any character that is not part of the map notation.
                        throw new IllegalArgumentException(
                                "Unknown map character: " + tile);
                }
            }
        }

        // Create the GameWorld, which also links neighbouring cells.
        return new GameWorld(
                grid,
                start,
                exit,
                blueprintSpawns,
                virusSpawns,
                humanSpawns);
    }
}
