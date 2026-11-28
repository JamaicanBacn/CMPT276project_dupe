package game;

import game.engine.GameController;
import game.engine.GameState;
import game.entity.BonusReward;
import game.entity.Player;
import game.entity.Reward;
import game.entity.StaticEnemy;
import game.map.Direction;
import game.map.GameWorld;
import game.map.MapGenerator;
import game.map.MapStructure;
import game.map.Position;
import game.ui.Hud;
import game.ui.PauseOverlay;
import game.ui.MainMenu;
import game.ui.EndOverlay;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Entry point for the Escape From Humanity game.
 *
 * @author Bhuvanesh Hari Kosaraju
 */
public class Main extends Application {

    private static final int TILE_SIZE = MapStructure.TILE_SIZE;

    private Game game;
    private Timeline hudTick;

    /** Records the previous stopwatch update time in nanoseconds. */
    private long previousTimerUpdate;

    /**
     * Creates the game window and starts the rendering thread.
     *
     * @param stage the primary JavaFX stage
     */
    @Override
    public void start(Stage stage) {
        // Generate the game world using the fixed map layout.

        GameWorld world = MapGenerator.generate();

        // Generate the game world using the fixed map layout.

        Canvas canvas = new Canvas(
                world.getCols() * TILE_SIZE,
                world.getRows() * TILE_SIZE);

        // Create the player at the map's starting position.
        Player player = new Player(world.getStart());

        // Create the game and assign the generated world.
        game = new Game(player, canvas);
        game.setWorld(world);

        MainMenu mainMenu = new MainMenu(
                () -> {
                    game.restart(canvas); // The world and rewards are already set up above.
                    canvas.requestFocus(); // Ensure the canvas receives keyboard input.
                },
                Platform::exit);

        // Add one power core on a free floor cell.
        game.addBonusReward(new BonusReward(new Position(5, 5), 20, 50));

        Hud hud = new Hud();
        GameController controller = game.getGameController();
        PauseOverlay pauseOverlay = new PauseOverlay(game);

        // EDIT 2 (NEW): end screen
        EndOverlay endOverlay = new EndOverlay(
                () -> {
                    game.restart(canvas);
                    canvas.requestFocus();
                },
                () -> game.EndGame()); // <- semicolon needed here

        // EDIT 3 (CHANGED): endOverlay added before mainMenu
        StackPane board = new StackPane(canvas, pauseOverlay, endOverlay, mainMenu);
        VBox root = new VBox(hud, board);
        root.setStyle("-fx-background-color: #0b0f1a;");
        VBox.setVgrow(board, Priority.ALWAYS);

        mainMenu.update(controller.getGameState());
        Scene scene = new Scene(root, 800, 600);

        // Handle player movement using WASD or the arrow keys.
        scene.setOnKeyPressed(event -> handleKeyPress(event, controller, game));

        stage.setTitle("Escape From Humanity");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        previousTimerUpdate = System.nanoTime();

        hudTick = new Timeline(new KeyFrame(Duration.millis(150), event -> {

            updateGameTimer(controller);

            game.tickEnemies();
            game.tickPowerCores();
            hud.update(controller);
            pauseOverlay.update(game.getGameController().getGameState());
            mainMenu.update(game.getGameController().getGameState());
            // show the win/lose screen with the final time
            endOverlay.update(
                    controller.getGameState(),
                    controller.getGameTimer().getElapsed(),
                    controller.getScore());
        }));
        hudTick.setCycleCount(Animation.INDEFINITE);
        hudTick.play();
    }

    /**
     * Handles keyboard input for player movement and game controls.
     *
     * @param event      the keyboard event
     * @param controller the game controller
     * @param game       the current game
     */
    void handleKeyPress(KeyEvent event, GameController controller, Game game) {

        if (event.getCode() == KeyCode.ESCAPE) {
            controller.pauseGame();
        }

        if (controller.getGameState() != GameState.PLAYING) {
            return;
        }

        game.movePlayer(directionFor(event.getCode()));
    }

    /**
 * Updates the game timer based on the current game state.
 * The timer only advances while the game is PLAYING.
 */
void updateGameTimer(GameController controller) {
    long currentTime = System.nanoTime();

    float elapsedSeconds =
            (currentTime - previousTimerUpdate) / 1_000_000_000.0f;

    previousTimerUpdate = currentTime;

    if (controller.getGameState() == GameState.PLAYING) {
        controller.getGameTimer().tick(elapsedSeconds);
    }
}

    /**
     * Maps a key code to a movement direction.
     *
     * @param code the pressed key
     * @return the direction, or null if the key is not a movement key
     */
    Direction directionFor(KeyCode code) {
        switch (code) {
            case W:
            case UP:
                return Direction.NORTH;
            case S:
            case DOWN:
                return Direction.SOUTH;
            case A:
            case LEFT:
                return Direction.WEST;
            case D:
            case RIGHT:
                return Direction.EAST;
            default:
                return null;
        }
    }

    /**
     * Stops the game when the application closes.
     */
    @Override
    public void stop() {

        if (hudTick != null) {
            hudTick.stop();
        }

        if (game != null) {
            game.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
