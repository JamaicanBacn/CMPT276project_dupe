package game.ui;

import game.engine.GameState;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class MainMenuTest extends FxTestSupport {

    /** Test that the menu contains the title and both buttons. */
    @Test
    void menuContents() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            VBox panel = (VBox) menu.getChildren().get(0);
            Label title = (Label) panel.getChildren().get(0);
            Button start = (Button) panel.getChildren().get(2);
            Button quit = (Button) panel.getChildren().get(3);

            assertTrue(menu.isVisible());
            assertEquals(4, panel.getChildren().size());
            assertEquals("ESCAPE FROM HUMANITY", title.getText());
            assertEquals("START GAME", start.getText());
            assertEquals("QUIT", quit.getText());
        });
    }

    /** Test that the menu is visible in the MENU state. */
    @Test
    void menuState() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            menu.update(GameState.PAUSED);
            menu.update(GameState.MENU);
            assertTrue(menu.isVisible());
        });
    }

    /** Test that the menu is hidden in every other game state. */
    @Test
    void otherStates() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            for (GameState state : GameState.values()) {
                if (state != GameState.MENU) {
                    menu.update(GameState.MENU);
                    menu.update(state);
                    assertFalse(menu.isVisible());
                }
            }
        });
    }

    /** Test that a null game state hides the menu. */
    @Test
    void nullState() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            menu.update(null);
            assertFalse(menu.isVisible());
        });
    }

    /** Test that the start button calls only the start action. */
    @Test
    void startButton() throws Throwable {
        runFx(() -> {
            AtomicInteger starts = new AtomicInteger();
            AtomicInteger quits = new AtomicInteger();
            MainMenu menu = new MainMenu(starts::incrementAndGet, quits::incrementAndGet);
            VBox panel = (VBox) menu.getChildren().get(0);
            Button start = (Button) panel.getChildren().get(2);

            assertEquals(0, starts.get());
            start.fire();
            assertEquals(1, starts.get());
            assertEquals(0, quits.get());
        });
    }

    /** Test that the quit button calls only the quit action. */
    @Test
    void quitButton() throws Throwable {
        runFx(() -> {
            AtomicInteger starts = new AtomicInteger();
            AtomicInteger quits = new AtomicInteger();
            MainMenu menu = new MainMenu(starts::incrementAndGet, quits::incrementAndGet);
            VBox panel = (VBox) menu.getChildren().get(0);
            Button quit = (Button) panel.getChildren().get(3);

            assertEquals(0, quits.get());
            quit.fire();
            assertEquals(1, quits.get());
            assertEquals(0, starts.get());
        });
    }

    /** Test the normal, hovered and focused styles of both buttons. */
    @Test
    void buttonHighlight() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            VBox panel = (VBox) menu.getChildren().get(0);
            Button[] buttons = {(Button) panel.getChildren().get(2),
                                (Button) panel.getChildren().get(3)};

            for (Button button : buttons) {
                assertTrue(button.getStyle().contains("#14202b"));
                setInteraction(button, "setHover", true);
                assertTrue(button.getStyle().contains("#302819"));
                setInteraction(button, "setFocused", true);
                assertTrue(button.getStyle().contains("#302819"));
                setInteraction(button, "setHover", false);
                assertTrue(button.getStyle().contains("#302819"));
                setInteraction(button, "setFocused", false);
                assertTrue(button.getStyle().contains("#14202b"));
            }
        });
    }
}
