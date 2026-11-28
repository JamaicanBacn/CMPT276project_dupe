package game.ui;

import game.audio.AudioManager;
import game.audio.Sound;
import game.engine.GameState;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Dark overlay shown when the game is won or lost. Displays a message,
 * the final time, and buttons to play again or return to the main menu.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public class EndOverlay extends StackPane {

    /** Style applied to the overlay buttons. */
    private static final String BUTTON_STYLE = "-fx-background-color: #16213a; -fx-text-fill: #9fb3c8; "
            + "-fx-border-color: #7cfc8a; -fx-cursor: hand;";

    /** Shows "YOU ESCAPED" or "YOU LOST". */
    private final Label title = new Label();

    /** Shows the final elapsed time. */
    private final Label timeLabel = new Label();

    /** Shows the final player score. */
    private final Label scoreLabel = new Label();

    /**
     * Creates the end overlay. It stays hidden until the game is won or lost.
     *
     * @param onPlayAgain action run when Play Again is pressed
     * @param onMainMenu  action run when Main Menu is pressed
     */
    public EndOverlay(Runnable onPlayAgain, Runnable onMainMenu) {
        setStyle("-fx-background-color: rgba(4, 8, 16, 0.85);");
        setVisible(false);

        title.setFont(Font.font("Consolas", FontWeight.BOLD, 32));

        timeLabel.setFont(Font.font("Consolas", FontWeight.NORMAL, 18));
        timeLabel.setTextFill(Color.WHITE);

        scoreLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 20));
        scoreLabel.setTextFill(Color.WHITE);

        Button playAgain = createButton("PLAY AGAIN", onPlayAgain);
        Button mainMenu = createButton("MAIN MENU", onMainMenu);

        VBox panel = new VBox(16, title, timeLabel, scoreLabel, playAgain, mainMenu);
        panel.setAlignment(Pos.CENTER);

        getChildren().add(panel);
        setAlignment(Pos.CENTER);
    }

    /**
     * Creates a styled button that plays the click sound and runs the
     * given action when pressed.
     *
     * @param text   the button text
     * @param action the action to run when pressed
     * @return the new button
     */
    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        button.setStyle(BUTTON_STYLE);
        button.setPrefWidth(200);
        button.setOnAction(event -> {
            AudioManager.play(Sound.UI_CLICK);
            action.run();
        });
        return button;
    }

    /**
     * Shows or hides the overlay based on the game state. When shown,
     * the message and time are updated to match the result.
     *
     * @param state          the current game state
     * @param elapsedSeconds the elapsed game time in seconds
     */
    public void update(GameState state, float elapsedSeconds, int score) {
        boolean ended = state == GameState.WON || state == GameState.LOST;
        setVisible(ended);

        if (!ended) {
            return;
        }

        if (state == GameState.WON) {
            title.setText("YOU ESCAPED");
            title.setTextFill(Color.web("#7cfc8a"));

            // NEW: Display score on the win screen.
            scoreLabel.setText("SCORE: " + score);
            scoreLabel.setVisible(true);

        } else {
            title.setText("YOU LOST");
            title.setTextFill(Color.web("#ff4d4d"));

            // NEW: Hide score on the lose screen.
            scoreLabel.setVisible(false);
        }

        int totalSeconds = (int) elapsedSeconds;
        timeLabel.setText(String.format("TIME %02d:%02d",
                totalSeconds / 60, totalSeconds % 60));
    }
}