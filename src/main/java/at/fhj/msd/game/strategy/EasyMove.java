package at.fhj.msd.game.strategy;

import java.util.Random;

import at.fhj.msd.game.dto.Move;

/**
 * Implements an easy move strategy by selecting a random empty cell
 * from the TicTacToe board.
 * <p>
 * This strategy simulates a weak opponent that does not follow any logic
 * or prediction, making it ideal for beginners or low difficulty settings.
 */
public class EasyMove implements MoveStrategy {

    /**
     * Selects a random empty position on the board and returns it as the next move.
     * <p>
     * The method counts the number of free (empty) fields on the board. If none
     * are free, it returns null indicating no valid moves are available.
     * Otherwise, it randomly selects an empty cell and returns a {@link Move}
     * object representing that position.
     * 
     * @param btnArray the current TicTacToe board represented as a 2D array of
     *                 strings,
     *                 where each cell is "X", "O", or "" (empty)
     * @return a {@link Move} representing a random empty position on the board,
     *         or {@code null} if no free positions are available
     */
    @Override
    public Move makeMove(String[][] btnArray) {

        boolean status = true;
        Random random = new Random();

        int freeFields = 0;

        System.out.println("Checking how many fields are empty");

        for (int r = 0; r < btnArray.length; r++) {
            for (int c = 0; c < btnArray[r].length; c++) {
                if (btnArray[r][c].isEmpty()) {
                    freeFields++;
                }
            }
        }

        if (freeFields == 0) {
            System.out.println("0 Freefields are empty");
            return null;
        }

        System.out.println(freeFields + " are empty");

        while (status) {

            int i = random.nextInt(3);
            int j = random.nextInt(3);
            if (btnArray[i][j].isEmpty()) {
                System.out.println("writing symbol into button");
                status = false;
                return new Move(i, j);

            }

        }

        return null;

    }

}
