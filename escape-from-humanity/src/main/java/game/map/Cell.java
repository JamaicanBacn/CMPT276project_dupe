package game.map;

import javafx.scene.image.Image;
import game.ui.Sprites;

/**
 * A walkable grid cell. A cell never blocks movement.
 * It keeps links to its four neighbours, null where there is none
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public class Cell extends MapStructure {

    /** Whether this is a floor, start or exit cell. */
    private final CellType type;

    private MapStructure north;
    private MapStructure east;
    private MapStructure south;
    private MapStructure west;

    /**
     * Creates a cell at the given position.
     *
     * @param position grid location
     * @param type     floor, start or exit
     */
    public Cell(Position position, CellType type, Sprites sprite) {
        super(position);
        this.type = type;
        this.image = new Image(sprite.getPath());
    }

    /**
     * Returns the kind of cell.
     *
     * @return the cell type
     */
    public CellType getType() {
        return type;
    }

    /**
     * Sets the four neighbours. Called by GameWorld after the grid is built.
     *
     * @param north structure above, or null
     * @param east  structure to the right, or null
     * @param south structure below, or null
     * @param west  structure to the left, or null
     */
    public void setNeighbours(MapStructure north, MapStructure east,
            MapStructure south, MapStructure west) {
        this.north = north;
        this.east = east;
        this.south = south;
        this.west = west;
    }

    /**
     * Returns the neighbour in the given direction.
     *
     * @param direction direction to look
     * @return the neighbouring structure, or null at the board edge
     */
    public MapStructure getNeighbour(Direction direction) {
        switch (direction) {
            case NORTH:
                return north;
            case EAST:
                return east;
            case SOUTH:
                return south;
            case WEST:
                return west;
            default:
                return null;
        }
    }

    /**
     * Checks whether this cell blocks movement.
     *
     * @return false, because cells are walkable
     */
    @Override
    public boolean isBlocking() {
        return false;
    }

}