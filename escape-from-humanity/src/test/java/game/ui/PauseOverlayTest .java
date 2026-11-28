package game.ui;

import game.engine.GameState;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the pause overlay without starting a game. */
class PauseOverlayTest extends FxTestSupport {

    // The game is only used when a button action is fired.

    /** Returns the panel containing the pause buttons. */
    private VBox getPanel(PauseOverlay overlay) {
        VBox layout = (VBox) overlay.getChildren().get(0);
        return (VBox) layout.getChildren().get(3);
    }

    /** Test that the overlay starts hidden and its buttons have action handlers. */
    @Test
    void overlayContents() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(null);
            VBox panel = getPanel(overlay);

            assertFalse(overlay.isVisible());
            assertFalse(overlay.isMouseTransparent());
            assertEquals("SYSTEM PAUSED", ((Label) panel.getChildren().get(0)).getText());
            assertEquals("RESUME", ((Button) panel.getChildren().get(2)).getText());
            assertEquals("RESTART", ((Button) panel.getChildren().get(3)).getText());
            assertEquals("MAIN MENU", ((Button) panel.getChildren().get(4)).getText());
            assertNotNull(((Button) panel.getChildren().get(2)).getOnAction());
            assertNotNull(((Button) panel.getChildren().get(3)).getOnAction());
            assertNotNull(((Button) panel.getChildren().get(4)).getOnAction());
        });
    }

    /** Test that the overlay is visible when the game is paused. */
    @Test
    void pausedState() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(null);
            overlay.update(GameState.PAUSED);
            assertTrue(overlay.isVisible());
        });
    }

    /** Test that the overlay is hidden in all non-paused states. */
    @Test
    void otherStates() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(null);
            for (GameState state : GameState.values()) {
                if (state != GameState.PAUSED) {
                    overlay.update(GameState.PAUSED);
                    overlay.update(state);
                    assertFalse(overlay.isVisible());
                }
            }
        });
    }

    /** Test that a null game state hides the overlay. */
    @Test
    void nullState() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(null);
            overlay.update(GameState.PAUSED);
            overlay.update(null);
            assertFalse(overlay.isVisible());
        });
    }

    /** Test that the panel and top spacing resize with the overlay. */
    @Test
    void resizeOverlay() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(null);
            VBox layout = (VBox) overlay.getChildren().get(0);
            Region top = (Region) layout.getChildren().get(0);
            VBox panel = getPanel(overlay);

            overlay.resize(800, 600);
            assertEquals(384, panel.getPrefWidth(), 0.001);
            assertEquals(48, top.getPrefHeight(), 0.001);
            overlay.resize(400, 300);
            assertEquals(192, panel.getPrefWidth(), 0.001);
            assertEquals(24, top.getPrefHeight(), 0.001);
            assertEquals(440, panel.getMaxWidth(), 0.001);
        });
    }

    /** Test the normal, hovered and focused styles of all pause buttons. */
    @Test
    void buttonHighlight() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(null);
            VBox panel = getPanel(overlay);
            Button[] buttons = {(Button) panel.getChildren().get(2),
                                (Button) panel.getChildren().get(3),
                                (Button) panel.getChildren().get(4)};

            for (Button button : buttons) {
                assertTrue(button.getStyle().contains("#131d1b"));
                setInteraction(button, "setHover", true);
                assertTrue(button.getStyle().contains("#26392e"));
                setInteraction(button, "setFocused", true);
                assertTrue(button.getStyle().contains("#26392e"));
                setInteraction(button, "setHover", false);
                assertTrue(button.getStyle().contains("#26392e"));
                setInteraction(button, "setFocused", false);
                assertTrue(button.getStyle().contains("#131d1b"));
            }
        });
    }
}
