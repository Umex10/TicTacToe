package at.fhj.msd.game.strategy;

import java.util.Map;

import at.fhj.msd.game.dto.Move;

/**
 * Implements a "hard" difficulty strategy for the computer opponent using the
 * Minimax algorithm with alpha-beta pruning.
 * <p>
 * This strategy simulates all possible future moves and outcomes to determine
 * the optimal move for the computer (player "O") and assumes the opponent
 * (player "X")
 * also plays optimally. Alpha-beta pruning improves performance by cutting off
 * branches in the game tree that do not affect the final decision.
 */
public class HardMove implements MoveStrategy {

    /**
     * Scoring system for end states.
     * - "X" (player): +1
     * - "O" (computer): -1
     * - "TIE": 0
     */
    Map<String, Integer> scores = Map.of(
            "X", 1,
            "O", -1,
            "TIE", 0);

    /**
     * Determines the best move for the computer using the Minimax algorithm.
     *
     * Video reference: https://www.youtube.com/watch?v=trKjYdBASyQ
     * 
     * @param btnArray the current game board state as a 2D array of strings
     * @return the optimal {@link Move} for the computer
     */
    @Override
    public Move makeMove(String[][] btnArray) {
        System.out.println("Making move for robot...");
        int bestScore = Integer.MAX_VALUE;
        Move bestMove = null;

        for (int r = 0; r < btnArray.length; r++) {
            for (int c = 0; c < btnArray[r].length; c++) {
                if (btnArray[r][c].isEmpty()) {
                    btnArray[r][c] = "O";
                    int score = minimax(btnArray, 0, true, Integer.MIN_VALUE, Integer.MAX_VALUE);
                    btnArray[r][c] = "";
                    if (score < bestScore) {
                        bestScore = score;
                        bestMove = new Move(r, c);
                    }
                }
            }
        }

        System.out.println("Firing button now...");
        return bestMove;
    }

    /**
     * Minimax algorithm with alpha-beta pruning to evaluate game outcomes.
     *
     * @param btnArray     the game board
     * @param depth        current recursion depth
     * @param isMaximizing true if it's the maximizing player's (X) turn
     * @param alpha        best already exploed move for the maximizer
     * @param beta         best already exploed move for the minimizer
     * @return a score representing the evaluation of the board
     */
    private int minimax(String[][] btnArray, int depth, boolean isMaximizing, int alpha, int beta) {
        String symbol = checkGameStatus(btnArray);
        if (symbol != null) {
            return scores.get(symbol);
        }

        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int r = 0; r < btnArray.length; r++) {
                for (int c = 0; c < btnArray[r].length; c++) {
                    if (btnArray[r][c].isEmpty()) {
                        btnArray[r][c] = "X";
                        int score = minimax(btnArray, depth + 1, false, alpha, beta);
                        btnArray[r][c] = "";
                        bestScore = Math.max(score, bestScore);
                        alpha = Math.max(alpha, bestScore);
                        if (beta <= alpha) {
                            break; // Beta cutoff
                        }
                    }
                }
            }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            for (int r = 0; r < btnArray.length; r++) {
                for (int c = 0; c < btnArray[r].length; c++) {
                    if (btnArray[r][c].isEmpty()) {
                        btnArray[r][c] = "O";
                        int score = minimax(btnArray, depth + 1, true, alpha, beta);
                        btnArray[r][c] = "";
                        bestScore = Math.min(score, bestScore);
                        beta = Math.min(beta, bestScore);
                        if (beta <= alpha) {
                            break; // Alpha cutoff
                        }
                    }
                }
            }
            return bestScore;
        }
    }

    /**
     * Checks if the game has ended and returns the result.
     * 
     * The method first checks if either player "X" or "O" has won using predefined
     * winning combinations (rows, columns, diagonals). If neither has won, it
     * checks whether the board is full, indicating a tie.
     * 
     * @param btnArray the current game board as a 2D array of Strings ("X", "O", or
     *                 "")
     * @return "X" if player X has won, "O" if player O has won, "TIE" if all fields
     *         are filled without a winner, or {@code null} if the game is still in
     *         progress
     */
    public String checkGameStatus(String[][] btnArray) {

        int[][][] solution = {
                // row 0
                {
                        { 0, 0 },
                        { 0, 1 },
                        { 0, 2 }
                },
                // row 1
                {
                        { 1, 0 },
                        { 1, 1 },
                        { 1, 2 }
                },
                // row 2
                {
                        { 2, 0 },
                        { 2, 1 },
                        { 2, 2 }
                },
                // column 0
                {
                        { 0, 0 },
                        { 1, 0 },
                        { 2, 0 }
                },
                // column 1
                {
                        { 0, 1 },
                        { 1, 1 },
                        { 2, 1 }
                },
                // column 2
                {
                        { 0, 2 },
                        { 1, 2 },
                        { 2, 2 }
                },
                // diagonal 1
                {
                        { 0, 0 },
                        { 1, 1 },
                        { 2, 2 }
                },
                // diagonal 2
                {
                        { 0, 2 },
                        { 1, 1 },
                        { 2, 0 }
                }

        };
        boolean xWin = checkWinForSymbol(btnArray, solution, "X");
        boolean oWin = checkWinForSymbol(btnArray, solution, "O");
        boolean tie = checkTie(btnArray);
        System.out.println("Check for X win: " + xWin);
        System.out.println("Check for O win: " + oWin);
        System.out.println("Check for TIE win: " + tie);

        if (xWin)
            return "X";
        else if (oWin)
            return "O";
        else if (tie)
            return "TIE";
        else
            return null;

    }

    /**
     * Checks whether the specified player symbol has achieved a winning
     * combination.
     *
     * This method iterates through all predefined winning combinations and verifies
     * whether all three positions in any combination are occupied by the specified
     * symbol.
     * 
     * @param btnArray the game board
     * @param solution the list of all possible winning combinations
     * @param symbol   the player symbol to check ("X" or "O")
     * @return {@code true} if the symbol has a winning combination, otherwise
     *         {@code false}
     */
    public boolean checkWinForSymbol(String[][] btnArray, int[][][] solution, String symbol) {

        for (int i = 0; i < solution.length; i++) {
            boolean win = true;
            for (int j = 0; j < solution[i].length; j++) {
                int row = solution[i][j][0];
                int column = solution[i][j][1];
                if (!btnArray[row][column].equals(symbol)) {
                    win = false;
                    break;
                }

            }
            if (win) {

                return true;
            }
        }
        return false;
    }

     /**
     * Checks whether the game board is full without a winner, indicating a tie.
     * 
     * The board is considered a tie if all fields are filled (i.e., no empty strings)
     * and no player has won.
     * 
     * @param btnArray the game board
     * @return {@code true} if the board is full and there is no winner, otherwise {@code false}
     */
    public boolean checkTie(String[][] btnArray) {
        boolean tie = true;
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                if (btnArray[i][j].isEmpty()) {
                    tie = false;

                }
            }

        }

        return tie;

    }
}
