package game.ui;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;

import java.lang.reflect.Method;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** Provides the JavaFX setup needed by the UI tests. */
abstract class FxTestSupport {
    private static boolean started;

    /** Starts the JavaFX toolkit once for both test classes. */
    private static synchronized void startJavaFx() throws Exception {
        if (!started) {
            FutureTask<Void> setup = new FutureTask<>(() -> {
                Platform.setImplicitExit(false);
                return null;
            });
            try {
                Platform.startup(setup);
            } catch (IllegalStateException e) {
                Platform.runLater(setup);
            }
            setup.get(20, TimeUnit.SECONDS);
            started = true;
        }
    }

    /**
     * Runs the assertions on the JavaFX application thread and propagates failures.
     *
     * @param test the setup and assertions to run on the JavaFX thread
     * @throws Throwable if toolkit startup or test execution fails
     */
    protected static void runFx(Runnable test) throws Throwable {
        startJavaFx();
        FutureTask<Void> task = new FutureTask<>(test, null);
        Platform.runLater(task);
        try {
            task.get(20, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            throw e.getCause();
        }
    }

    /**
     * Verifies that hover and keyboard focus each highlight a button and that
     * removing both restores its original style.
     *
     * @param button the menu button to exercise
     */
    protected static void assertHoverAndFocusHighlight(Button button) {
        String idleStyle = button.getStyle();

        setInteraction(button, "setHover", true);
        String highlightedStyle = button.getStyle();
        assertNotEquals(idleStyle, highlightedStyle, "Hover should highlight " + button.getText());

        setInteraction(button, "setHover", false);
        assertEquals(idleStyle, button.getStyle(), "Leaving the button should restore its style");

        setInteraction(button, "setFocused", true);
        assertEquals(highlightedStyle, button.getStyle(), "Focus alone should highlight the button");

        setInteraction(button, "setHover", true);
        setInteraction(button, "setHover", false);
        assertEquals(highlightedStyle, button.getStyle(), "Focus should keep the highlight after hover leaves");

        setInteraction(button, "setHover", true);
        setInteraction(button, "setFocused", false);
        assertEquals(highlightedStyle, button.getStyle(), "Hover should keep the highlight after focus leaves");

        setInteraction(button, "setHover", false);
        assertEquals(idleStyle, button.getStyle(), "The idle style should return when both states clear");
    }

    /**
     * Changes a protected JavaFX interaction property without a visible window.
     *
     * @param node the control whose property should change
     * @param setter the JavaFX hover or focus setter
     * @param value the new interaction state
     */
    private static void setInteraction(Node node, String setter, boolean value) {
        try {
            Method method = Node.class.getDeclaredMethod(setter, boolean.class);
            method.setAccessible(true);
            method.invoke(node, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
