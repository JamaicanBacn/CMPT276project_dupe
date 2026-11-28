package game.ui;

import game.engine.GameState;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javafx.scene.control.Button;

import javafx.scene.layout.Region;



import javafx.geometry.Insets;
import javafx.scene.text.TextAlignment;

public class MainMenu extends StackPane {

    public MainMenu(Runnable onStart, Runnable onQuit) {
        setStyle(
            "-fx-background-color: " +
            "radial-gradient(center 50% 42%, radius 75%, #182633, #070a10);"
        );
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        Label title = new Label("ESCAPE FROM HUMANITY");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);
        title.setTextAlignment(TextAlignment.CENTER);
        title.setStyle(
            "-fx-font-family: 'Monospaced';" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #bce2ab;"
        );

        Button startButton = createButton("START GAME");
        Button quitButton = createButton("QUIT");

        startButton.setOnAction(event -> onStart.run());
        quitButton.setOnAction(event -> onQuit.run());

        Region divider = new Region();
        divider.setMinHeight(2);
        divider.setPrefHeight(2);
        divider.setMaxHeight(2);
        divider.setStyle("-fx-background-color: #526d63;");

        VBox panel = new VBox(14, title, divider, startButton, quitButton);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxWidth(420);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        panel.setStyle(
            "-fx-background-color: #536b61, #070b10, #101923;" +
            "-fx-background-insets: 0, 2, 5;" +
            "-fx-background-radius: 0;" +
            "-fx-padding: 26;"
        );

        getChildren().add(panel);
    }

    public void update(GameState state) {
        setVisible(state == GameState.MENU);
    }

    private Button createButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);

        String baseStyle =
            "-fx-background-radius: 0;" +
            "-fx-border-radius: 0;" +
            "-fx-border-width: 1 1 1 4;" +
            "-fx-font-family: 'Monospaced';" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11 18;" +
            "-fx-alignment: center-left;" +
            "-fx-cursor: hand;";

        String idleStyle = baseStyle +
            "-fx-background-color: #14202b;" +
            "-fx-border-color: #344856 #344856 #344856 #547763;" +
            "-fx-text-fill: #c0d3c6;";

        String highlightedStyle = baseStyle +
            "-fx-background-color: #302819;" +
            "-fx-border-color: #a78a48 #a78a48 #a78a48 #ffd277;" +
            "-fx-text-fill: #ffe2a0;";

        Runnable refreshStyle = () -> {
            boolean highlighted = button.isHover() || button.isFocused();
            button.setStyle(highlighted ? highlightedStyle : idleStyle);
        };

        button.hoverProperty().addListener(
            (property, oldValue, newValue) -> refreshStyle.run()
        );
        button.focusedProperty().addListener(
            (property, oldValue, newValue) -> refreshStyle.run()
        );

        refreshStyle.run();
        return button;
    }
}
