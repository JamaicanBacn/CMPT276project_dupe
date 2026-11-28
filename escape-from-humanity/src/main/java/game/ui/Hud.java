package game.ui;

import game.engine.GameController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Top HUD bar showing score, blueprints and the power-core timer.
 * Reads its values from the game controller once per tick.
 *
 * @author Connor Nguyen
 * @author Sarah Zeng
 */
public class Hud extends HBox {

    private final Label scoreLabel = new Label();
    private final Label blueprintLabel = new Label();

    /** Displays the elapsed game time. */
    private final Label timerLabel = new Label();

    /**
     * Creates the HUD bar with placeholder values.
     */
    public Hud() {
        setSpacing(32);
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(0, 24, 0, 24));
        setMinHeight(72);
        setPrefHeight(72);
        setStyle("-fx-background-color: #0b0f1a;");

        scoreLabel.setTextFill(Color.web("#7cfc8a"));
        blueprintLabel.setTextFill(Color.web("#4da3ff"));
        timerLabel.setTextFill(Color.web("#ffffff"));

        for (Label label : new Label[] { scoreLabel, blueprintLabel, timerLabel }) {
            label.setFont(Font.font("Consolas", FontWeight.BOLD, 18));
        }

        getChildren().addAll(scoreLabel, blueprintLabel, timerLabel);
        update(null);
    }

    /**
     * Updates every HUD value from the controller.
     *
     * @param controller the game controller, or null to show placeholders
     */
    public void update(GameController controller) {
        if (controller == null) {
            scoreLabel.setText("SCORE 000");
            blueprintLabel.setText("BLUEPRINTS 00/10");
            timerLabel.setText("TIME 00:00");
            return;
        }

        scoreLabel.setText(String.format("SCORE %03d", controller.getScore()));
        blueprintLabel.setText(
                String.format("BLUEPRINTS %02d/10", controller.getBlueprints()));
        updateTimer(controller.getGameTimer().getElapsed());
    }

     /**
     * Updates the elapsed time displayed in the HUD.
     *     *
     * @param elapsedSeconds the elapsed game time in seconds
     */
    private void updateTimer(float elapsedSeconds) {
        int totalSeconds = (int) elapsedSeconds;

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        timerLabel.setText(
                String.format("TIME %02d:%02d", minutes, seconds));
    }
}
