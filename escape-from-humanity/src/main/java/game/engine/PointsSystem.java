package game.engine;

/**
 * Tracks the player's upgrade points. Points are added when rewards are
 * collected and removed when viruses are triggered. A negative score
 * means the player has been defeated.
 *
 * @author Connor Nguyen
 */
public class PointsSystem {

    /** Current upgrade point total */
    private int score;

    /**
     * Adds points to the current score. A negative amount deducts points.
     *
     * @param amount points to add
     */
    public void addPoints(int amount) {
        score += amount;
    }

    /**
     * Resets the score to zero, used when a new game starts
     */
    public void reset() {
        score = 0;
    }

    /**
     * Returns the current score
     *
     * @return the upgrade point total
     */
    public int getScore() {
        return score;
    }

    /**
     * Tells whether the score has dropped below zero
     *
     * @return true if the player has been defeated
     */
    public boolean isDefeated() {
        return score < 0;
    }
}
