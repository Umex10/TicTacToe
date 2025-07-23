package at.fhj.msd.game.dto;

import java.io.Serializable;

/**
 * Represents a message sent to indicate a player's move in a game.
 * <p>
 * Contains the game session ID, the action type, and the coordinates of the
 * move (row and column).
 * Implements {@link Serializable} to allow transmission over a network.
 */
public class MoveMessage implements Serializable {

    public String gameID;
    public String action;
    public int row;
    public int col;

    /**
     * Constructs a new {@code MoveMessage} with specified game ID, action, row, and
     * column.
     *
     * @param gameID the unique game session identifier
     * @param action the action string describing the move
     * @param row    the row index of the move
     * @param col    the column index of the move
     */
    public MoveMessage(String gameID, String action, int row, int col) {
        this.gameID = gameID;
        this.action = action;
        this.row = row;
        this.col = col;
    }

    /**
     * Returns a string representation of the move message.
     *
     * @return formatted string with game ID, action, row, and column
     */
    @Override
    public String toString() {
        return String.format("MOVE-MESSAGE --- GameID: %s; Action: %s, row: %d; col: %d", this.gameID, this.action,
                this.row, this.col);
    }

}
