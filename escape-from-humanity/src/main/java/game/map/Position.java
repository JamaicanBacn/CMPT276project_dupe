package game.map;

/**
 * An immutable row and column location on the game board.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public class Position {

    private final int row;
    private final int col;

    /**
     * Creates a position.
     *
     * @param row zero-based row index (top is 0)
     * @param col zero-based column index (left is 0)
     */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** @return the zero-based column index */
    public int col() {
        return col;
    }

    /** @return the zero-based row index */
    public int row() {
        return row;
    }

    /**
     * Checks whether another object has the same row and column.
     *
     * @param other the object to compare with
     * @return true if both positions have the same coordinates
     */
    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Position position
                && row == position.row && col == position.col);
    }

    /**
     * Generates a hash code based on row and column.
     *
     * @return the hash code for this position
     */
    @Override
    public int hashCode() {
        // Preserve the Objects.hash(row, col) result without boxing the coordinates.
        return 31 * (31 + row) + col;
    }

    /**
     * Returns a readable string containing the row and column.
     *
     * @return a string representation of this position
     */
    @Override
    public String toString() {
        return "Position[row = " + row + ", col = " + col + "]";
    }
}
