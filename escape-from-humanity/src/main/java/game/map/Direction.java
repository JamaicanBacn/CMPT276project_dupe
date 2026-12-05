package game.map;

/**
 * Represents the four movement directions available on the game board
 * 
 * @author Bhuvanesh Hari Kosaraju
 */
public enum Direction {

    NORTH(-1, 0),
    SOUTH(1, 0),
    EAST(0, 1),
    WEST(0, -1);

    private final int rowOffset;
    private final int colOffset;

    Direction(int rowOffset, int colOffset) {
        this.rowOffset = rowOffset;
        this.colOffset = colOffset;
    }

    Position stepFrom(int row, int col) {
        return new Position(row + rowOffset, col + colOffset);
    }
}
