package at.fhj.msd.game.strategy;

import java.util.Random;

import at.fhj.msd.game.dto.Move;

/**
 * Implements a medium difficulty move strategy by randomly alternating between
 * easy (random moves) and hard (minimax with alpha-beta pruning) strategies.
 * <p>
 * This approach introduces unpredictability and simulates a player who plays
 * well most of the time, but occasionally makes mistakes.
 */
public class MediumMove implements MoveStrategy {

    Move move;

    /**
     * Decides on the next move by randomly choosing between
     * an easy move (random) and a hard move (minimax).
     * 
     * @param btnArray the current game board as a 2D array of strings representing
     *                 cell states
     * @return the selected Move object containing the coordinates for the move
     */
    @Override
    public Move makeMove(String[][] btnArray) {
        EasyMove easyMove = new EasyMove();
        HardMove hardMove = new HardMove();

        Random rnd = new Random();

        if (rnd.nextInt(2) == 1) {
            System.out.println("calculating move with easy");
            move = easyMove.makeMove(btnArray);
        } else {
            System.out.println("calculating move with hard");
            move = hardMove.makeMove(btnArray);
        }

        return move;
    }

}
