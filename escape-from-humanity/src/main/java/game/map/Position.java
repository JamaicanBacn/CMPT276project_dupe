package game.map;

import java.util.Objects;

/**
 * A row/column location on game board. Immutable.
 * 
 * @author Bhuvanesh Hari Kosaraju
 */

public class Position {

    private final int row;
    private final int col;

    /**
     * Creates a position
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
     * Checks whether another object has the same row and column
     * 
     * @param o the object to compare with
     * @return true if both positions have the same cordinates, false otherwise
     */
    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }
        if (!(o instanceof Position)) {
            return false;
        }

        Position other = (Position) o;

        return row == other.row && col == other.col;
    }

    /**
     * Generates a hash code based on row and column
     * 
     * @return the hash cde for this position
     */
    @Override
    public int hashCode() {

        return Objects.hash(row, col);
    }

    /**
     * Returns a readable string containing the row and col
     * 
     * @return a string representation of this position
     */
    @Override
    public String toString() {

        return "Position[row = " + row + ", col = " + col + "]";
    }
}
