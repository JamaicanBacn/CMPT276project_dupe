package game.map;

import game.ui.Sprites;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;

public class Background {
   
    private List<Background_Tile> backgroundTiles;

    public Background(Sprites sprite , int rows , int cols) {
        backgroundTiles = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Position position = new Position(row, col);
                Background_Tile tile = new Background_Tile(position, sprite);
                backgroundTiles.add(tile);
            }
        }
    }

    public void draw(GraphicsContext gc) {
        for (Background_Tile tile : backgroundTiles) {
            tile.draw(gc);
        }
    }


}
