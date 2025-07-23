package at.fhj.msd.game.strategy;

import java.io.Serializable;

import at.fhj.msd.game.dto.Move;

/**
 * Functional interface representing the strategy for the robot's move in the Tic Tac Toe game.
 * <p>
 * This interface defines the general method {@code makeMove}, which is implemented
 * by specific strategies such as Easy, Medium, and Hard difficulty levels.
 * Each implementation determines how the robot selects its next move based on the current
 * state of the game board.
 * </p>
 * <p>
 * The interface is marked as {@link FunctionalInterface}, allowing it to be used
 * with lambda expressions or method references.
 * </p>
 */
@FunctionalInterface
public interface MoveStrategy extends Serializable {

    /**
     * Determines the robot's next move based on the current state of the game board.
     *
     * @param btnArray a 2D array representing the current state of the game board,
     *                 where each element is either "X", "O", or an empty string.
     * @return a {@link Move} object representing the robot's chosen move (row and column).
     */
    public Move makeMove(String[][] btnArray);

}
