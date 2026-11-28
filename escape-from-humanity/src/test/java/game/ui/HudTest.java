package game.ui;

import game.JavaFxTestSupport;
import game.audio.AudioManager;
import game.engine.GameController;
import game.entity.Reward;
import game.map.Position;

import javafx.scene.control.Label;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the HUD.
 *
 * @author Connor Nguyen
 */
class HudTest {

    private Hud hud;
    private GameController controller;

    @BeforeAll
    static void initJavaFx() {
        JavaFxTestSupport.init();
        AudioManager.setMuted(true);
    }

    @AfterAll
    static void restoreAudio() {
        AudioManager.setMuted(false);
    }

    @BeforeEach
    void setUp() {
        hud = new Hud();
        controller = new GameController();
        controller.startGame();
    }

    @Test
    void constructor_showsPlaceholders() {
        assertEquals("SCORE 000", textAt(0));
        assertEquals("BLUEPRINTS 00/10", textAt(1));
        assertEquals("TIME 00:00", textAt(2));
    }

    @Test
    void update_showsZeroScoreAndBlueprints() {
        hud.update(controller);

        assertEquals("SCORE 000", textAt(0));
        assertEquals("BLUEPRINTS 00/10", textAt(1));
        assertEquals("TIME 00:00", textAt(2));
    }

    @Test
    void update_afterReward_showsScoreAndBlueprints() {
        controller.handleReward(new Reward(new Position(0, 0), 10));

        hud.update(controller);

        assertEquals("SCORE 010", textAt(0));
        assertEquals("BLUEPRINTS 01/10", textAt(1));
    }

    @Test
    void update_formatsElapsedTime() {
        controller.getGameTimer().tick(65f);

        hud.update(controller);

        assertEquals("TIME 01:05", textAt(2));
    }

    @Test
    void update_null_restoresPlaceholders() {
        controller.handleReward(new Reward(new Position(0, 0), 10));
        hud.update(controller);

        hud.update(null);

        assertEquals("SCORE 000", textAt(0));
        assertEquals("BLUEPRINTS 00/10", textAt(1));
        assertEquals("TIME 00:00", textAt(2));
    }

    private String textAt(int index) {
        return ((Label) hud.getChildren().get(index)).getText();
    }
}
