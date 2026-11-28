package game.ui;

import game.engine.GameState;
import game.Game;
import game.audio.AudioManager;
import game.audio.Sound;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javafx.scene.control.Button;

import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Dark overlay shown while the game is paused.
 *
 * @author Connor Nguyen
 */
public class PauseOverlay extends StackPane {

    /**
     * Creates the pause overlay. It stays hidden until the game pauses.
     */
   public PauseOverlay( Game game) {
    
    setStyle("-fx-background-color: rgba(2, 5, 8, 0.88);");
    setVisible(false);
    setMouseTransparent(false);

    Label title = new Label("ESCAPE FROM HUMANITY");
    title.setFont(Font.font("Monospaced", FontWeight.BOLD, 36));
    title.setTextFill(Color.web("#8ba995"));

    Label subtitle = new Label("[ CONNECTION SUSPENDED ]");
    subtitle.setFont(Font.font("Monospaced", 14));
    subtitle.setTextFill(Color.web("#65796c"));

    VBox titlePanel = new VBox(8, title, subtitle);
    titlePanel.setAlignment(Pos.CENTER);

    Label pauseMsg = new Label("SYSTEM PAUSED");
    pauseMsg.setFont(Font.font("Monospaced", FontWeight.BOLD, 26));
    pauseMsg.setTextFill(Color.web("#b6c7a5"));

    Label divider = new Label("────────────────────");
    divider.setTextFill(Color.web("#40594c"));

    Button resumeButton = new Button("RESUME");
    Button restartButton = new Button("RESTART");
    Button mainMenuButton = new Button("MAIN MENU");

    String normalStyle =
        "-fx-background-color: #131d1b;" +
        "-fx-background-radius: 0;" +
        "-fx-border-color: #40594c;" +
        "-fx-border-radius: 0;" +
        "-fx-border-width: 2;" +
        "-fx-text-fill: #9aaf9d;" +
        "-fx-font-family: 'Monospaced';" +
        "-fx-font-size: 18;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 24;";

    String selectedStyle =
        "-fx-background-color: #26392e;" +
        "-fx-background-radius: 0;" +
        "-fx-border-color: #b0c590;" +
        "-fx-border-radius: 0;" +
        "-fx-border-width: 2;" +
        "-fx-text-fill: #d6e3bd;" +
        "-fx-font-family: 'Monospaced';" +
        "-fx-font-size: 18;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 12 24;";

    for (Button button : new Button[]{
            resumeButton, restartButton, mainMenuButton}) {

        button.setMaxWidth(Double.MAX_VALUE);

        // Highlight for both mouse hover and keyboard focus.
        Runnable updateStyle = () -> {
            boolean selected = button.isHover() || button.isFocused();
            button.setStyle(selected ? selectedStyle : normalStyle);
        };

        button.hoverProperty().addListener(
            (observable, oldValue, newValue) -> updateStyle.run()
        );

        button.focusedProperty().addListener(
            (observable, oldValue, newValue) -> updateStyle.run()
        );

        updateStyle.run();
    }

    Label hint = new Label("[ ESC ] RETURN TO SIMULATION");
    hint.setFont(Font.font("Monospaced", 12));
    hint.setTextFill(Color.web("#748578"));

    VBox panel = new VBox(
        16,
        pauseMsg,
        divider,
        resumeButton,
        restartButton,
        mainMenuButton,
        hint
    );

    panel.setAlignment(Pos.CENTER);
    panel.setMaxHeight(Region.USE_PREF_SIZE);

    panel.setStyle(
        "-fx-background-color: #0b1110;" +
        "-fx-border-color: #526a59;" +
        "-fx-border-width: 3;" +
        "-fx-background-radius: 0;" +
        "-fx-border-radius: 0;" +
        "-fx-padding: 28;"
    );

    // Responsive width, limited so the menu doesn't become too wide.
    panel.prefWidthProperty().bind(widthProperty().multiply(0.48));
    panel.setMaxWidth(440);

    // Position the title with proportional space above it.
    Region topSpace = new Region();
    topSpace.prefHeightProperty().bind(heightProperty().multiply(0.08));
    topSpace.setMinHeight(Region.USE_PREF_SIZE);
    topSpace.setMaxHeight(Region.USE_PREF_SIZE);

    // Flexible spaces keep the menu below the title without overlap.
    Region middleSpace = new Region();
    Region bottomSpace = new Region();

    VBox.setVgrow(middleSpace, Priority.ALWAYS);
    VBox.setVgrow(bottomSpace, Priority.ALWAYS);

    VBox layout = new VBox(
        topSpace,
        titlePanel,
        middleSpace,
        panel,
        bottomSpace
    );
    layout.setAlignment(Pos.TOP_CENTER);


    resumeButton.setOnAction(event -> {
        AudioManager.play(Sound.UI_CLICK);
        game.getGameController().resumeGame();
    });
    
    restartButton.setOnAction(event -> {
        AudioManager.play(Sound.UI_CLICK);
        game.restart(game.getGameRenderer().getCanvas());
    });

    mainMenuButton.setOnAction(event -> 
        {AudioManager.play(Sound.UI_CLICK);
            game.EndGame();
        });

    getChildren().add(layout);
    }
    /**
     * Shows or hides the overlay based on the game state.
     *
     * @param state the current game state
     */
    public void update(GameState state) {
        setVisible(state == GameState.PAUSED);
    }
}
