package game.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for PointsSystem.
 *
 * @author Connor Nguyen
 */
class PointsSystemTest {

    private PointsSystem points;

    @BeforeEach
    void setUp() {
        points = new PointsSystem();
    }

    @Test
    void addPoints_positive_increasesScore() {
        points.addPoints(10);

        assertEquals(10, points.getScore());
    }

    @Test
    void addPoints_negative_deducts() {
        points.addPoints(15);
        points.addPoints(-5);

        assertEquals(10, points.getScore());
    }

    @Test
    void negativeScore_setsDefeated() {
        points.addPoints(-1);

        assertTrue(points.isDefeated());
    }

    @Test
    void zeroScore_isNotDefeated() {
        points.addPoints(5);
        points.addPoints(-5);

        assertEquals(0, points.getScore());
        assertFalse(points.isDefeated());
    }

    @Test
    void reset_clearsScoreAndDefeat() {
        points.addPoints(-20);
        assertTrue(points.isDefeated());

        points.reset();

        assertEquals(0, points.getScore());
        assertFalse(points.isDefeated());
    }
}
