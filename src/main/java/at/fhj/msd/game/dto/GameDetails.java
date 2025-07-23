package at.fhj.msd.game.dto;

import java.io.Serializable;

import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.Player;

/**
 * Represents the details of a game session, including the current board state,
 * session information, difficulty level, player details, and unique game ID.
 * <p>
 * Implements {@link Serializable} for network transmission or persistence.
 */
public class GameDetails implements Serializable {

    public String[][] boardstate;
    public Session session;
    public String difficulty;
    public Player player;
    public String gameID;

    /**
     * Constructs a new {@code GameDetails} object.
     *
     * @param boardState the current board state as a 2D string array
     * @param session    the session information for this game
     * @param difficulty the difficulty level of the game
     * @param player     the player in this game
     * @param gameID     the unique game session ID
     */
    public GameDetails(String[][] boardState, Session session, String difficulty, Player player, String gameID) {
        this.boardstate = boardState;
        this.session = session;
        this.difficulty = difficulty;
        this.player = player;
        this.gameID = gameID;

    }

}
