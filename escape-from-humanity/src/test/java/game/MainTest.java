package game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Tests the initialization of the main game application.
 * Verifies that the main window and game components are
 * created when the application starts.
 * 
 * @author Sarah Zeng
 */
class MainTest {

    /**
     * Initializes the JavaFX toolkit before running tests.
     */
    @BeforeAll
    static void setUp() {
        JavaFxTestSupport.init();
    }

    /**
     * Tests that starting the application creates and displays the main window.
     */
    @Test
    void testStartCreatesMainWindow() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                Main main = new Main();
                Stage stage = new Stage();

                try {
                    main.start(stage);

                    assertTrue(stage.isShowing());
                    assertNotNull(stage.getScene());
                    assertEquals("Escape From Humanity", stage.getTitle());
                } finally {
                    main.stop();
                    stage.close();
                }
            } catch (Throwable e) {
                error.set(e);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(10, TimeUnit.SECONDS),
                "JavaFX operation timed out");

        if (error.get() != null) {
            fail("Main application failed to start", error.get());
        }
    }
}
