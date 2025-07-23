package at.fhj.msd.game.engine;

import java.io.Serializable;

import at.fhj.msd.game.strategy.MoveStrategy;

/**
 * Represents a game session containing the game state and the strategy for
 * moves.
 * <p>
 * Identified uniquely by a {@code gameID}. Implements {@link Serializable} for
 * network transmission.
 */
public class GameSession implements Serializable {

    public String gameID;
    public Game game;
    public MoveStrategy moveStrategy;

    /**
     * Constructs a new {@code GameSession} with the given game ID, game instance,
     * and move strategy.
     *
     * @param gameID       unique identifier of the game session
     * @param game         the game instance holding the game state
     * @param moveStrategy the strategy used for making moves (can be null for human
     *                     players)
     */
    public GameSession(String gameID, Game game, MoveStrategy moveStrategy) {
        this.gameID = gameID;
        this.game = game;
        this.moveStrategy = moveStrategy;
    }

    /**
     * Compares this {@code GameSession} to another object for equality.
     * <p>
     * Two {@code GameSession} objects are considered equal if they have the same
     * {@code gameID}.
     *
     * @param other the object to compare with
     * @return {@code true} if the other object is a {@code GameSession} with the
     *         same {@code gameID}, {@code false} otherwise
     */
    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (!(other instanceof GameSession))
            return false;
        GameSession gameSession = (GameSession) other;
        return gameSession.gameID.equals(this.gameID);
    }

}
