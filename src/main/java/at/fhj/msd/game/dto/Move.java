package at.fhj.msd.game.dto;

import java.io.Serializable;

/**
 * Represents a move in the Tic Tac Toe game.
 * <p>
 * This class is designed to encapsulate a single move, including the row and column
 * of the game board where the move is made. It allows moves to be transferred as objects
 * between different parts of the application, such as between the
 */
public class Move implements Serializable {

    public int r;
    public int c;

    public Move(int r, int c) {
        this.r = r;
        this.c = c;
    }

    @Override
    public String toString() {
        return String.format("MOVE ---- row: %d; col: %d", this.r, this.c);
    }

}
