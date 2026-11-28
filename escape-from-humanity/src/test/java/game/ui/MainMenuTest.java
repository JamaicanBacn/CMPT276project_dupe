package game.ui;

import game.engine.GameState;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the main menu's layout, visibility, and action callbacks. */
class MainMenuTest extends FxTestSupport {

    /** Verifies the centered panel presents the title, divider, Start, and Quit in order. */
    @Test
    void displaysTitleDividerAndActionsInOrder() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            VBox panel = panelOf(menu);

            assertEquals(Pos.CENTER, menu.getAlignment());
            assertEquals(Pos.CENTER, panel.getAlignment());
            assertEquals(4, panel.getChildren().size());
            assertEquals("ESCAPE FROM HUMANITY",
                    assertInstanceOf(Label.class, panel.getChildren().get(0)).getText());
            assertTrue(assertInstanceOf(Region.class, panel.getChildren().get(1)).getPrefHeight() > 0);
            assertEquals("START GAME", assertInstanceOf(Button.class, panel.getChildren().get(2)).getText());
            assertEquals("QUIT", assertInstanceOf(Button.class, panel.getChildren().get(3)).getText());
        });
    }

    /** Verifies both actions can receive keyboard focus and fill the panel's available width. */
    @Test
    void actionsAreFocusableAndCanFillThePanel() throws Throwable {
        runFx(() -> {
            VBox panel = panelOf(new MainMenu(() -> {}, () -> {}));
            for (Button button : List.of(buttonAt(panel, 2), buttonAt(panel, 3))) {
                assertTrue(button.isFocusTraversable(), button.getText());
                assertTrue(button.getMaxWidth() >= panel.getMaxWidth(), button.getText());
            }
        });
    }

    /** Verifies the menu is available as soon as it is created. */
    @Test
    void startsVisible() throws Throwable {
        runFx(() -> assertTrue(new MainMenu(() -> {}, () -> {}).isVisible()));
    }

    /**
     * Verifies that entering a non-menu state hides a previously visible menu.
     *
     * @param state the state entered after leaving the title screen
     */
    @ParameterizedTest
    @EnumSource(value = GameState.class, names = "MENU", mode = EnumSource.Mode.EXCLUDE)
    void leavingMenuHidesIt(GameState state) throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            menu.update(GameState.MENU);

            menu.update(state);

            assertFalse(menu.isVisible());
        });
    }

    /** Verifies that the same menu becomes visible again when gameplay returns to MENU. */
    @Test
    void returningToMenuShowsItAgain() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            menu.update(GameState.PLAYING);
            assertFalse(menu.isVisible());

            menu.update(GameState.MENU);

            assertTrue(menu.isVisible());
        });
    }

    /** Verifies a missing game state hides the menu. */
    @Test
    void nullStateHidesMenu() throws Throwable {
        runFx(() -> {
            MainMenu menu = new MainMenu(() -> {}, () -> {});
            menu.update(GameState.MENU);

            menu.update(null);

            assertFalse(menu.isVisible());
        });
    }

    /** Verifies showing the menu leaves callbacks idle until a player activates a button. */
    @Test
    void visibilityChangesDoNotInvokeCallbacks() throws Throwable {
        runFx(() -> {
            List<String> actions = new ArrayList<>();
            MainMenu menu = new MainMenu(() -> actions.add("start"), () -> actions.add("quit"));

            menu.update(GameState.MENU);
            menu.update(GameState.PLAYING);
            menu.update(GameState.MENU);

            assertTrue(actions.isEmpty());
        });
    }

    /** Verifies one activation of Start invokes the start callback exactly once. */
    @Test
    void startInvokesOnlyStartCallback() throws Throwable {
        runFx(() -> {
            List<String> actions = new ArrayList<>();
            MainMenu menu = new MainMenu(() -> actions.add("start"), () -> actions.add("quit"));

            buttonAt(panelOf(menu), 2).fire();

            assertEquals(List.of("start"), actions);
        });
    }

    /** Verifies one activation of Quit invokes the quit callback exactly once. */
    @Test
    void quitInvokesOnlyQuitCallback() throws Throwable {
        runFx(() -> {
            List<String> actions = new ArrayList<>();
            MainMenu menu = new MainMenu(() -> actions.add("start"), () -> actions.add("quit"));

            buttonAt(panelOf(menu), 3).fire();

            assertEquals(List.of("quit"), actions);
        });
    }

    /** Verifies that mouse and keyboard interaction highlight both main-menu actions. */
    @Test
    void bothActionsHighlightOnHoverAndFocus() throws Throwable {
        runFx(() -> {
            VBox panel = panelOf(new MainMenu(() -> {}, () -> {}));
            assertHoverAndFocusHighlight(buttonAt(panel, 2));
            assertHoverAndFocusHighlight(buttonAt(panel, 3));
        });
    }

    /**
     * Finds the panel inside the main menu.
     *
     * @param menu the menu under test
     * @return the menu's only child panel
     */
    private static VBox panelOf(MainMenu menu) {
        assertEquals(1, menu.getChildren().size());
        return assertInstanceOf(VBox.class, menu.getChildren().getFirst());
    }

    /**
     * Returns a button at the specified position in the panel.
     *
     * @param panel the main menu panel
     * @param index the expected child position
     * @return the button at that position
     */
    private static Button buttonAt(VBox panel, int index) {
        return assertInstanceOf(Button.class, panel.getChildren().get(index));
    }
}
