package at.fhj.msd.game.dto;

import java.io.Serializable;

/**
 * Represents an information message sent between client and server.
 * <p>
 * Contains a game identifier and an action string describing the message type.
 * Implements {@link Serializable} to allow transmission over object streams.
 */
public class Information implements Serializable {

    public String gameID;
    public String action;

    /**
     * Constructs a new Information object with the specified game ID and action.
     *
     * @param gameID the unique identifier for the game session
     * @param action the action or command associated with this message
     */
    public Information(String gameID, String action) {
        this.gameID = gameID;
        this.action = action;
    }

    /**
     * Returns a string representation of this Information object,
     * showing the game ID and action.
     *
     * @return formatted string with gameID and action details
     */
    @Override
    public String toString() {
        return String.format("GameID: %s; Action: %s", this.gameID, this.action);
    }
}
