package at.fhj.msd.util.game.board;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class BoardUtils {

    @FXML
    Button[][] btnArray;

    public BoardUtils(Button[][] btnArray) {
        this.btnArray = btnArray;

    }

    /**
     * Converts a 2D array of {@link Button} objects into a 2D array of their text
     * values.
     *
     * @return a 3x3 string array containing the current board state
     */
    public String[][] makeStringArray() {
        String[][] boardState = new String[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                boardState[r][c] = btnArray[r][c].getText();
            }
        }
        return boardState;
    }

    /**
     * Updates the text of each button in the button array based on the provided
     * board state.
     *
     * @param boardState a 3x3 string array representing the desired state of the
     *                   board
     */
    public void updateButtonArray(String[][] boardState) {

        for (int r = 0; r < boardState.length; r++) {
            for (int c = 0; c < boardState[r].length; c++) {
                this.btnArray[r][c].setText(boardState[r][c]);

            }
        }
    }

    /**
     * Disables all buttons in the game grid.
     * <p>
     * Iterates over the two-dimensional button array {@code btnArray} and sets each
     * button
     * to disabled. This prevents user interaction, e.g. while waiting for the bot
     * or after the game has ended.
     * </p>
     */
    public void disableButtons() {
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setDisable(true);
            }
        }
    }

    /**
     * Enables all buttons in the game grid.
     * <p>
     * Iterates over the two-dimensional button array {@code btnArray} and sets each
     * button
     * to enabled. This reactivates the buttons so that the user can make a move.
     * </p>
     */
    public void enableButtons() {
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setDisable(false);
            }
        }
    }

    public void clearButtons() {
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {

                btnArray[i][j].setText("");
            }
        }
    }

    public void fireButton(int row, int col) {
        this.btnArray[row][col].fire();
    }
}
