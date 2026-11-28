package game;

import javafx.application.Platform;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Test helper that starts the JavaFX toolkit once per test run.
 * Entities such as Wall, Cell, Barrier, Reward and Player load an Image
 * in their constructors, and Image needs the toolkit to be running.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public final class JavaFxTestSupport {

    /** True once the toolkit has been started. */
    private static boolean started;

    private JavaFxTestSupport() {
    }

    /**
     * Starts the JavaFX toolkit if it is not already running. Safe to call
     * from every test class, any number of times.
     */
    public static synchronized void init() {
        if (started) {
            return;
        }

        CountDownLatch ready = new CountDownLatch(1);
        try {
            Platform.startup(ready::countDown);
        } catch (IllegalStateException alreadyRunning) {
            ready.countDown();
        }

        try {
            if (!ready.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("JavaFX toolkit did not start");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while starting JavaFX", e);
        }

        started = true;
    }
}