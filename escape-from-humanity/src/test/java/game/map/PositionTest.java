package game.map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Position.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
class PositionTest {

    /**
     * Verifies that the constructor stores the row and column it was given.
     */
    @Test
    void constructor_storesRowAndCol() {
        Position p = new Position(1, 2);

        assertEquals(1, p.row());
        assertEquals(2, p.col());
    }

    /**
     * Verifies that two positions with the same row and column are equal.
     */
    @Test
    void equals_sameCoordinates_returnsTrue() {
        assertEquals(new Position(3, 4), new Position(3, 4));
    }

    /**
     * Verifies that positions with a different row or column are not equal.
     */
    @Test
    void equals_differentCoordinates_returnsFalse() {
        Position p = new Position(3, 4);

        assertNotEquals(p, new Position(4, 4));
        assertNotEquals(p, new Position(3, 5));
    }

    /**
     * Verifies that a position is equal to itself.
     */
    @Test
    void equals_sameInstance_returnsTrue() {
        Position p = new Position(0, 0);

        assertTrue(p.equals(p));
    }

    /**
     * Verifies that a position is never equal to null or to another type.
     */
    @Test
    void equals_nullOrOtherType_returnsFalse() {
        Position p = new Position(1, 1);

        assertFalse(p.equals(null));
        assertFalse(p.equals("Position[row = 1, col = 1]"));
    }

    /**
     * Verifies that equal positions produce the same hash code.
     */
    @Test
    void hashCode_equalPositions_matches() {
        assertEquals(new Position(5, 6).hashCode(), new Position(5, 6).hashCode());
    }

    /**
     * Verifies the readable string format.
     */
    @Test
    void toString_containsRowAndCol() {
        assertEquals("Position[row = 2, col = 7]", new Position(2, 7).toString());
    }
}