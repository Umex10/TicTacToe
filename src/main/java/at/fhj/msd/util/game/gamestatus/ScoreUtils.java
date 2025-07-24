package at.fhj.msd.util.game.gamestatus;

import javafx.scene.control.Label;

public class ScoreUtils {

    /**
     * Increments the numeric score displayed in the given label by 1.
     * <p>
     * This is typically called when a player wins or when a tie occurs
     *
     * @param lblScore the label whose score text should be updated (e.g. "Score:
     *                 3")
     */
    public static void setScore(Label lblScore) {

        String score = lblScore.getText();
        String cleanScore = makeCleanScore(score);
        int scoreInt = Integer.parseInt(cleanScore);
        scoreInt++;
        lblScore.setText(Integer.toString(scoreInt));

    }

    /**
     * Extracts and returns only the symbol ("X" or "O") from a given string.
     * <p>
     * Useful to determine which symbol is referenced in label content.
     *
     * @param score the full label string (e.g. "Streak by X: 6")
     * @return the character "X" or "O", if present
     */
    public static String makeCleanScore(String score) {
        return score.replaceAll("[^0-9]", "");
    }

    /**
     * Increments the score of the player who owns the current symbol.
     * <p>
     * If the symbol is "X", it updates the human player’s score.
     * If the symbol is "O", it updates the robot’s score.
     *
     * @param currentSymbol the symbol of the current player ("X" or "O")
     */
    public static String makeCleanSymbol(String score) {
        return score.replaceAll("[^XO]", "");
    }

    public static void setScoreOnRightLabel(String currentSymbol, Label realPlayer, Label variablePlayer) {
        if (currentSymbol.equals("X")) {
            setScore(realPlayer);
        } else {
            setScore(variablePlayer);
        }
    }

    public static void setTurn(Label lblturn, String text) {
        lblturn.setText(text);
    }

}
