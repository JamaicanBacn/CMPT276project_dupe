package game.ui;

import javafx.application.Platform;
import javafx.scene.Node;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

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

    /** Runs a test on the JavaFX application thread. */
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

    /** Changes the protected hover or focus property for structural testing. */
    protected static void setInteraction(Node node, String setter, boolean value) {
        try {
            Method method = Node.class.getDeclaredMethod(setter, boolean.class);
            method.setAccessible(true);
            method.invoke(node, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
