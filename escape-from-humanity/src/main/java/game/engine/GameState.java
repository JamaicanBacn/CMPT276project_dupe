package game.engine;

/**
 * The states the game can be in. The game loop switches between these
 * when the player starts, pauses, wins or loses.
 *
 * @author Connor Nguyen
 */
public enum GameState {

    /** Title screen, no game in progress */
    MENU,

    /** Game is running and accepting input */
    PLAYING,

    /** Game is frozen but can be resumed */
    PAUSED,

    /** Player reached the exit after collecting all blueprints */
    WON,

    /** Player was caught or the score dropped below zero */
    LOST
}
