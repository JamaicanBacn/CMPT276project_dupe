package game.engine;

/**
 * Tracks the elapsed game time while the game is running.
 *
 * @author Connor Nguyen
 * @author Sarha Zeng
 */
public class Timer {

    /** Total elapsed time in seconds. */
    private float elapsed;

    /** True while the stopwatch is running. */
    private boolean running;

    /**
     * Creates a stopwatch starting at zero.
     */
    public Timer() {
        this.elapsed = 0;
        this.running = false;
    }

    /**
     * Starts or resumes the stopwatch.
     */
    public void start() {
        running = true;
    }

    /**
     * Pauses the stopwatch without resetting elapsed time.
     */
    public void stop() {
        running = false;
    }

    /**
     * Advances the stopwatch by the given amount of time.
     *
     * @param seconds elapsed time in seconds
     */
    public void tick(float seconds) {
        if (running) {
            elapsed += seconds;
        }
    }

    /**
     * Resets the stopwatch to zero.
     */
    public void reset() {
        elapsed = 0;
        running = false;
    }

    /**
     * Returns the elapsed time.
     *
     * @return elapsed time in seconds
     */
    public float getElapsed() {
        return elapsed;
    }

    /**
     * Checks whether the stopwatch is running.
     *
     * @return true if running
     */
    public boolean isRunning() {
        return running;
    }
}
