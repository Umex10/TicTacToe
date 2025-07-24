package at.fhj.msd.util.game.gamestatus;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.dto.Information;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.util.game.board.BoardUtils;


public class StatusManager {

    private Client client;
    private Session session;
    private BoardUtils boardUtils;
    private StatusCodes statuscodes;
    private StatusView view;

    public StatusManager(Client client, Session session, BoardUtils boardUtils, StatusCodes statusCodes,
            StatusView view) {
        this.client = client;
        this.session = session;
        this.boardUtils = boardUtils;
        this.statuscodes = statusCodes;
        this.view = view;

    }

    /**
     * Checks the current game status after a symbol has been placed.
     * <p>
     * Determines whether the game has a winner, a tie, or is still ongoing,
     * and updates the UI and game state accordingly.
     * </p>
     * 
     * <p>
     * If a winner is detected:
     * <ul>
     * <li>Sets the winner in the game backend.</li>
     * <li>Disables all game buttons.</li>
     * <li>Updates the winner's score label.</li>
     * <li>Adds the current symbol to the ongoing streak.</li>
     * <li>Calls {@code updateStreaks()} to manage current and longest streaks.</li>
     * <li>Sends an {@link Information} object with the action "Leaderboard - Win"
     * to the server
     * to update the leaderboard after a win.</li>
     * </ul>
     * </p>
     * 
     * <p>
     * If a tie is detected:
     * <ul>
     * <li>Sets the winner as "TIE".</li>
     * <li>Disables all game buttons.</li>
     * <li>Updates the tie score label.</li>
     * <li>Extracts numeric values from the current and longest streak labels.</li>
     * <li>Calls {@code checkCases()} with the current symbol and streak
     * values.</li>
     * <li>Resets the current streak label.</li>
     * <li>Clears the current streak list.</li>
     * <li>Sends an {@link Information} object with the action "Leaderboard - Tie"
     * to the server
     * to update the leaderboard after a tie.</li>
     * </ul>
     * </p>
     * 
     * <p>
     * This method now also ensures leaderboard synchronization between client and
     * server
     * by sending the appropriate {@link Information} action after each game status
     * check.
     * </p>
     *
     * @param currentSymbol The symbol ("X" or "O") that was last played.
     */

    public void checkGameStatus(String currentSymbol) {

        this.boardUtils.enableButtons(); // To ensure that game.checkWin() works properly

        statuscodes.winOrTieRequest();

        boolean isWin = (boolean) client.read();
        boolean isTie = (boolean) client.read();

        if (isWin) {

            statuscodes.WinnerRequest();

            String currentPlayer = (String) client.read();

            statuscodes.updateLeaderboardWinRequest();

            ScoreUtils.setTurn(view.lblTurn, "Game Finished! " + currentPlayer + " has WON!");
            this.boardUtils.disableButtons();

            ScoreUtils.setScoreOnRightLabel(currentSymbol, view.lblPlayerScore, view.lblVariablePlayerScore);

            session.addToStreak(currentSymbol);

            updateStreaks(currentSymbol);

            return;

        }

        if (isTie) {

            statuscodes.updateLeaderboardTieRequest();

            ScoreUtils.setTurn(view.lblTurn, "Game Finished! It's a TIE!");
            this.boardUtils.disableButtons();
            ScoreUtils.setScore(view.lblTieScore);

            String cleanCurrentStreak = ScoreUtils.makeCleanScore(view.lblCurrentStreak.getText());
            String cleanLongestStreak = ScoreUtils.makeCleanScore(view.lblLongestStreak.getText());

            checkCases(currentSymbol, cleanCurrentStreak, cleanLongestStreak);

            view.lblCurrentStreak.setText("0");

            session.clearStreak();

        }
    }

    /**
     * Updates the current and longest streaks after a win.
     *
     * If the current symbol continues its winning streak:
     * - The current streak score is incremented.
     * - The current streak label is updated accordingly.
     *
     * If the opponent's streak was broken:
     * - The current and longest streak values are cleaned.
     * - Calls checkCases() to evaluate and update streaks as necessary.
     *
     * @param currentSymbol The symbol ("X" or "O") that just won.
     */

    public void updateStreaks(String currentSymbol) {

        if (session.checkForStreak(currentSymbol)) {

            ScoreUtils.setScore(view.lblCurrentStreak);
            String score = view.lblCurrentStreak.getText();

            view.lblCurrentStreak.setText(String.format("By %s: %s", currentSymbol, score));
        } else {

            String cleanCurrentStreak = ScoreUtils.makeCleanScore(view.lblCurrentStreak.getText());
            String cleanLongestStreak = ScoreUtils.makeCleanScore(view.lblLongestStreak.getText());

            checkCases(currentSymbol, cleanCurrentStreak, cleanLongestStreak);

        }

    }

    /**
     * Core logic to compare and update the current and longest win streaks.
     * This method is called after a tie or when a streak is broken.
     *
     * Behavior:
     * - If current streak < longest streak:
     * - Only current streak is reset and updated with the new winner.
     *
     * - If current streak > longest streak:
     * - Both current and longest streaks are updated.
     * - Longest streak is replaced with the new higher streak.
     *
     * - If current streak == longest streak:
     * - Current streak is reset and updated.
     * - Longest streak is only updated if the full streak labels differ.
     *
     * In all cases:
     * - The session's internal streak list is cleared and reset with the current
     * symbol.
     *
     * @param currentSymbol      The symbol ("X" or "O") that just played.
     * @param cleanCurrentStreak Numeric value of the current streak (extracted from
     *                           label).
     * @param cleanLongestStreak Numeric value of the longest streak (extracted from
     *                           label).
     */
    public void checkCases(String currentSymbol, String cleanCurrentStreak, String cleanLongestStreak) {

        if (Integer.parseInt(cleanCurrentStreak) < Integer.parseInt(cleanLongestStreak)) {

            if (currentSymbol.equals("X")) {

                view.lblCurrentStreak.setText(String.format("By %s: %s", "X", "1"));

            } else {

                view.lblCurrentStreak.setText(String.format("By %s: %s", "O", "1"));

            }

            session.clearStreak();
            session.addToStreak(currentSymbol);

        } else if (Integer.parseInt(cleanCurrentStreak) > Integer.parseInt(cleanLongestStreak)) {

            if (currentSymbol.equals("X")) {

                view.lblCurrentStreak.setText(String.format("By %s: %s", "X", "1"));
                view.lblLongestStreak.setText(String.format("By %s: %s", "O", cleanCurrentStreak));

            } else {

                view.lblCurrentStreak.setText(String.format("By %s: %s", "O", "1"));
                view.lblLongestStreak.setText(String.format("By %s: %s", "X", cleanCurrentStreak));
            }

            session.clearStreak();

            session.addToStreak(currentSymbol);

        } else {

            session.clearStreak();

            session.addToStreak(currentSymbol);

            String wholeCurrentStreak = view.lblCurrentStreak.getText();
            String wholeLongestStreak = view.lblLongestStreak.getText();

            if (currentSymbol.equals("X")) {

                view.lblCurrentStreak.setText(String.format("By %s: %s", "X", "1"));
            } else {

                view.lblCurrentStreak.setText(String.format("By %s: %s", "O", "1"));
            }

            if (wholeCurrentStreak.equals(wholeLongestStreak)) {
                return;
            }

            view.lblLongestStreak.setText(String.format("By %s, %s: %s", "X", "O", cleanLongestStreak));

        }
    }
}
