package game.map;

import game.ui.Sprites;

import java.util.ArrayList;
import java.util.List;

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

    private static final int ROWS = MAP.length;
    private static final int COLS = MAP[0].length();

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
        MapStructure[][] grid = new MapStructure[ROWS][COLS];
        Position start = null;
        Position exit = null;
        List<Position> blueprintSpawns = new ArrayList<>();
        List<Position> virusSpawns = new ArrayList<>();
        List<Position> humanSpawns = new ArrayList<>();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Position position = new Position(row, col);
                char tile = MAP[row].charAt(col);
                grid[row][col] = createStructure(tile, position);

                switch (tile) {
                    case 'S' -> start = position;
                    case 'E' -> exit = position;
                    case 'R' -> blueprintSpawns.add(position);
                    case 'V' -> virusSpawns.add(position);
                    case 'H' -> humanSpawns.add(position);
                }
            }
        }

        return new GameWorld(grid, start, exit, blueprintSpawns, virusSpawns, humanSpawns);
    }

    private static MapStructure createStructure(char tile, Position position) {
        return switch (tile) {
            case '#' -> new Wall(position, isBoundary(position), Sprites.WALL_STRAIGHT_A);
            case 'B' -> new Barrier(position, Sprites.RACK_DAMAGED);
            case 'S' -> new Cell(position, CellType.START, Sprites.FLOOR_PLAIN);
            case 'E' -> new Cell(position, CellType.EXIT, Sprites.FLOOR_PLAIN);
            case '.', 'R', 'V', 'H' -> new Cell(position, CellType.FLOOR, Sprites.FLOOR_PLAIN);
            default -> throw new IllegalArgumentException("Unknown map character: " + tile);
        };
    }

    private static boolean isBoundary(Position position) {
        return position.row() == 0 || position.row() == ROWS - 1
                || position.col() == 0 || position.col() == COLS - 1;
    }
}
