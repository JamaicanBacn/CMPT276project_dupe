package game.ui;

import game.Game;
import game.audio.AudioManager;
import game.engine.GameController;
import game.engine.GameState;
import game.entity.Player;
import game.entity.Reward;
import game.map.Position;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the pause menu's layout, visibility, and effects on a running game. */
class PauseOverlayTest extends FxTestSupport {
    private static final int REWARD_POINTS = 10;
    private static final float ELAPSED_SECONDS = 12.5f;
    private static final int RESUME = 2;
    private static final int RESTART = 3;
    private static final int MAIN_MENU = 4;

    /** Verifies the title and suspended-connection message are centered above the menu. */
    @Test
    void displaysTitleAndSubtitleAboveActions() throws Throwable {
        runFx(() -> {
            VBox layout = layoutOf(new PauseOverlay(newGame(new Canvas())));
            VBox titlePanel = assertInstanceOf(VBox.class, layout.getChildren().get(1));

            assertEquals(Pos.TOP_CENTER, layout.getAlignment());
            assertEquals(Pos.CENTER, titlePanel.getAlignment());
            assertEquals(2, titlePanel.getChildren().size());
            assertEquals("ESCAPE FROM HUMANITY",
                    assertInstanceOf(Label.class, titlePanel.getChildren().get(0)).getText());
            assertEquals("[ CONNECTION SUSPENDED ]",
                    assertInstanceOf(Label.class, titlePanel.getChildren().get(1)).getText());
        });
    }

    /** Verifies the pause message, action order, and return hint in the centered panel. */
    @Test
    void displaysPauseMessageActionsAndHintInOrder() throws Throwable {
        runFx(() -> {
            VBox panel = panelOf(new PauseOverlay(newGame(new Canvas())));

            assertEquals(Pos.CENTER, panel.getAlignment());
            assertEquals(6, panel.getChildren().size());
            assertEquals("SYSTEM PAUSED",
                    assertInstanceOf(Label.class, panel.getChildren().get(0)).getText());
            assertFalse(assertInstanceOf(Label.class, panel.getChildren().get(1)).getText().isBlank());
            assertEquals("RESUME", buttonAt(panel, RESUME).getText());
            assertEquals("RESTART", buttonAt(panel, RESTART).getText());
            assertEquals("MAIN MENU", buttonAt(panel, MAIN_MENU).getText());
            assertEquals("[ ESC ] RETURN TO SIMULATION",
                    assertInstanceOf(Label.class, panel.getChildren().get(5)).getText());
        });
    }

    /** Verifies all pause actions can receive keyboard focus and stretch with the panel. */
    @Test
    void actionsAreFocusableAndCanFillThePanel() throws Throwable {
        runFx(() -> {
            VBox panel = panelOf(new PauseOverlay(newGame(new Canvas())));
            for (Button button : List.of(buttonAt(panel, RESUME), buttonAt(panel, RESTART),
                    buttonAt(panel, MAIN_MENU))) {
                assertTrue(button.isFocusTraversable(), button.getText());
                assertTrue(button.getMaxWidth() >= panel.getMaxWidth(), button.getText());
            }
        });
    }

    /** Verifies the overlay starts hidden and can receive mouse input when shown. */
    @Test
    void startsHiddenAndAcceptsMouseInput() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(newGame(new Canvas()));

            assertFalse(overlay.isVisible());
            assertFalse(overlay.isMouseTransparent());
        });
    }

    /** Verifies the same overlay appears each time an active game is paused. */
    @Test
    void appearsOnRepeatedPauses() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(newGame(new Canvas()));

            overlay.update(GameState.PAUSED);
            assertTrue(overlay.isVisible());
            overlay.update(GameState.PLAYING);
            assertFalse(overlay.isVisible());
            overlay.update(GameState.PAUSED);
            assertTrue(overlay.isVisible());
        });
    }

    /**
     * Verifies each non-paused state hides a previously visible overlay.
     *
     * @param state the game state entered after leaving PAUSED
     */
    @ParameterizedTest
    @EnumSource(value = GameState.class, names = "PAUSED", mode = EnumSource.Mode.EXCLUDE)
    void leavingPausedStateHidesOverlay(GameState state) throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(newGame(new Canvas()));
            overlay.update(GameState.PAUSED);

            overlay.update(state);

            assertFalse(overlay.isVisible());
        });
    }

    /** Verifies a missing game state hides a previously visible pause overlay. */
    @Test
    void nullStateHidesOverlay() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(newGame(new Canvas()));
            overlay.update(GameState.PAUSED);

            overlay.update(null);

            assertFalse(overlay.isVisible());
        });
    }

    /** Verifies the panel and top space scale with the overlay and the panel has a width limit. */
    @Test
    void scalesPanelAndTopSpaceWithOverlay() throws Throwable {
        runFx(() -> {
            PauseOverlay overlay = new PauseOverlay(newGame(new Canvas()));
            Region topSpace = assertInstanceOf(Region.class, layoutOf(overlay).getChildren().getFirst());
            VBox panel = panelOf(overlay);

            overlay.resize(800, 600);
            assertEquals(384, panel.getPrefWidth(), 0.001);
            assertEquals(48, topSpace.getPrefHeight(), 0.001);
            overlay.resize(400, 300);
            assertEquals(192, panel.getPrefWidth(), 0.001);
            assertEquals(24, topSpace.getPrefHeight(), 0.001);
            assertEquals(440, panel.getMaxWidth(), 0.001);
        });
    }

    /** Verifies mouse and keyboard interaction highlight the three pause actions. */
    @Test
    void allActionsHighlightOnHoverAndFocus() throws Throwable {
        runFx(() -> {
            VBox panel = panelOf(new PauseOverlay(newGame(new Canvas())));
            assertHoverAndFocusHighlight(buttonAt(panel, RESUME));
            assertHoverAndFocusHighlight(buttonAt(panel, RESTART));
            assertHoverAndFocusHighlight(buttonAt(panel, MAIN_MENU));
        });
    }

    /** Verifies Resume continues the same run with its renderer, score, and elapsed time. */
    @Test
    void resumePreservesProgressAndRestartsTimer() throws Throwable {
        withPausedGame((game, overlay) -> {
            GameController controller = game.getGameController();
            GameRenderer renderer = game.getGameRenderer();

            buttonAt(panelOf(overlay), RESUME).fire();
            overlay.update(controller.getGameState());

            assertEquals(GameState.PLAYING, controller.getGameState());
            assertFalse(overlay.isVisible());
            assertSame(renderer, game.getGameRenderer());
            assertEquals(REWARD_POINTS, controller.getScore());
            assertEquals(1, controller.getBlueprints());
            assertEquals(ELAPSED_SECONDS, controller.getGameTimer().getElapsed());
            controller.getGameTimer().tick(1);
            assertEquals(ELAPSED_SECONDS + 1, controller.getGameTimer().getElapsed());
        });
    }

    /** Verifies Restart clears progress and starts a fresh run on the existing canvas. */
    @Test
    void restartClearsProgressAndReusesCanvas() throws Throwable {
        withPausedGame((game, overlay) -> {
            GameController controller = game.getGameController();
            GameRenderer renderer = game.getGameRenderer();
            Canvas canvas = renderer.getCanvas();

            buttonAt(panelOf(overlay), RESTART).fire();
            overlay.update(controller.getGameState());

            assertEquals(GameState.PLAYING, controller.getGameState());
            assertFalse(overlay.isVisible());
            assertNotSame(renderer, game.getGameRenderer());
            assertSame(canvas, game.getCanvas());
            assertEquals(0, controller.getScore());
            assertEquals(0, controller.getBlueprints());
            assertEquals(0f, controller.getGameTimer().getElapsed());
            assertTrue(controller.getGameTimer().isRunning());
        });
    }

    /** Verifies Main Menu ends the run, clears progress, and shows the title menu. */
    @Test
    void mainMenuEndsRunAndReturnsToTitleScreen() throws Throwable {
        withPausedGame((game, overlay) -> {
            GameController controller = game.getGameController();
            MainMenu mainMenu = new MainMenu(() -> {}, () -> {});
            mainMenu.update(controller.getGameState());
            assertFalse(mainMenu.isVisible());

            buttonAt(panelOf(overlay), MAIN_MENU).fire();
            overlay.update(controller.getGameState());
            mainMenu.update(controller.getGameState());

            assertEquals(GameState.MENU, controller.getGameState());
            assertFalse(overlay.isVisible());
            assertTrue(mainMenu.isVisible());
            assertEquals(0, controller.getScore());
            assertEquals(0, controller.getBlueprints());
            assertFalse(controller.getGameTimer().isRunning());
            controller.getGameTimer().tick(1);
            assertEquals(0f, controller.getGameTimer().getElapsed());
        });
    }

    /**
     * Runs one action against a paused game with progress and stops the game afterward.
     * Audio is muted during the test so the results are independent of the sound device.
     *
     * @param test the assertions to run with the game and its visible pause overlay
     * @throws Throwable if JavaFX setup or the test fails
     */
    private static void withPausedGame(BiConsumer<Game, PauseOverlay> test) throws Throwable {
        runFx(() -> {
            Canvas canvas = new Canvas(800, 600);
            Game game = newGame(canvas);
            boolean wasMuted = AudioManager.isMuted();
            AudioManager.setMuted(true);
            try {
                game.start(canvas);
                GameController controller = game.getGameController();
                controller.handleReward(new Reward(new Position(2, 2), REWARD_POINTS));
                controller.getGameTimer().tick(ELAPSED_SECONDS);
                controller.pauseGame();

                PauseOverlay overlay = new PauseOverlay(game);
                overlay.update(controller.getGameState());
                assertEquals(GameState.PAUSED, controller.getGameState());
                assertTrue(overlay.isVisible());

                test.accept(game, overlay);
            } finally {
                game.stop();
                AudioManager.setMuted(wasMuted);
            }
        });
    }

    /**
     * Creates a game with a player at the map's starting position.
     *
     * @param canvas the canvas assigned to the game
     * @return a game that has not started
     */
    private static Game newGame(Canvas canvas) {
        return new Game(new Player(new Position(1, 1)), canvas);
    }

    /**
     * Finds the layout that contains the title, spacing, and action panel.
     *
     * @param overlay the pause overlay under test
     * @return the overlay's only child layout
     */
    private static VBox layoutOf(PauseOverlay overlay) {
        assertEquals(1, overlay.getChildren().size());
        VBox layout = assertInstanceOf(VBox.class, overlay.getChildren().getFirst());
        assertEquals(5, layout.getChildren().size());
        return layout;
    }

    /**
     * Finds the panel containing the pause message and actions.
     *
     * @param overlay the pause overlay under test
     * @return the pause action panel
     */
    private static VBox panelOf(PauseOverlay overlay) {
        return assertInstanceOf(VBox.class, layoutOf(overlay).getChildren().get(3));
    }

    /**
     * Returns a button at the specified position in the panel.
     *
     * @param panel the pause action panel
     * @param index the expected child position
     * @return the button at that position
     */
    private static Button buttonAt(VBox panel, int index) {
        return assertInstanceOf(Button.class, panel.getChildren().get(index));
    }
}
