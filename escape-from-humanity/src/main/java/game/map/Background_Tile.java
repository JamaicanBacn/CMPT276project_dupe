package game.map;

import game.ui.Sprites;

public class Background_Tile extends MapStructure {

    /**
     * Creates a background tile at the given position
     *
     * @param position grid location
     */

    public Background_Tile(Position position , Sprites sprite) {
        super(position);
        this.image = sprite.getImage();
    }


    public boolean isBlocking() {
        return false;
    }
    
}
