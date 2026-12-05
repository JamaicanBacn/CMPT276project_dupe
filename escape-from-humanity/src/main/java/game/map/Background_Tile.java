package game.map;

import game.ui.Sprites;

public class Background_Tile extends MapStructure {

    /**
     * Creates a background tile at the given position
     *
     * @param position grid location
     * @param sprite   the tile's sprite
     */

    public Background_Tile(Position position, Sprites sprite) {
        super(position, sprite);
    }


    public boolean isBlocking() {
        return false;
    }
    
}
