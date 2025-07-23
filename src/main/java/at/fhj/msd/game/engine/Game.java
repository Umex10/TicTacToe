package at.fhj.msd.game.engine;

import java.io.Serializable;
import java.util.Random;


/**
 * Manages the logic for a single Tic Tac Toe game session.
 * 
 * This class handles turn switching, win/tie checks, and keeps track of
 * players,
 * the session, and the board state (represented by a 2D array of buttons).
 * 
 * It is used in single-player and multiplayer modes to determine outcomes and
 * manage the current state of a game.
 */
public class Game implements Serializable {

    private GamePlayer gamePlayer1;
    private GamePlayer gamePlayer2;
    public GamePlayer currentPlayer;
    private Session session;

    private GamePlayer winner;
    private GamePlayer looser;

    public boolean isWin;
    public boolean isTie;

    public String[][] field;

    /**
     * Constructs a new Game instance with the provided button grid.
     * 
     * @param field A 3x3 array of JavaFX Buttons representing the game board.
     */
    public Game(String[][] field) {
        this.field = field;
        this.winner = null;
        this.looser = null;
        this.isWin = false;
        this.isTie = false;
    }

    /**
     * Randomly determines which player should start the game.
     * 
     * @return 0 if the first player should start, 1 if the second player should
     *         start.
     */
    public int start() {
        Random rnd = new Random();
        return rnd.nextInt(2);
    }

    public GamePlayer getGamePlayer1() {
        return this.gamePlayer1;
    }

    public GamePlayer getGamePlayer2() {
        return this.gamePlayer2;
    }

    public GamePlayer getWinner() {
        return this.winner;
    }

    public GamePlayer getLooser() {
        return this.looser;
    }

    public void setWinner(GamePlayer gamePlayer) {

        if (gamePlayer == null) {
            this.winner = null;
            this.looser = null;
        }

        this.winner = gamePlayer;
        if (this.gamePlayer1.equals(gamePlayer)) {
            this.looser = this.gamePlayer2;
        } else {
            this.looser = this.gamePlayer1;
        }
    }

    public void setGamePlayer(GamePlayer gamePlayer1, GamePlayer gamePlayer2) {
        this.gamePlayer1 = gamePlayer1;
        this.gamePlayer2 = gamePlayer2;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public void setNewTurns() {
        if (this.gamePlayer1.getMyTurn()) {
            this.gamePlayer1.setMyTurn(false);
            this.gamePlayer2.setMyTurn(true);
            this.currentPlayer = this.gamePlayer2;
        } else {
            this.gamePlayer1.setMyTurn(true);
            this.currentPlayer = this.gamePlayer1;
            this.gamePlayer2.setMyTurn(false);
        }

    }

    @Override
    public String toString() {
        if (this.winner == null | this.looser == null) {
            return "TIE";
        } else {
            return String.format("%s Won", this.winner);
        }
    }

    /**
     * Checks if the given player has won the game.
     * <p>
     * This method evaluates the current state of the game board against a predefined
     * 3D solution array, which contains all possible winning combinations (rows, columns, diagonals).
     * If the player's symbol matches any of the winning combinations, the game is marked as won.
     * </p>
     * <p>
     * If a win is detected:
     * <ul>
     * <li>The {@code isWin} flag is set to {@code true}.</li>
     * <li>The {@code isTie} flag is set to {@code false}.</li>
     * <li>The winner is set using {@link #setWinner(GamePlayer)}.</li>
     * </ul>
     * </p>
     *
     * @param gamePlayer the player whose win condition is being checked
     * @return {@code true} if the player has won, {@code false} otherwise
     */
    public boolean checkWin(GamePlayer gamePlayer) {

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
        boolean win = true;
        for (int i = 0; i < solution.length; i++) {
            win = true;
            for (int j = 0; j < solution[i].length; j++) {
                int row = solution[i][j][0];
                int column = solution[i][j][1];
                if (!field[row][column].equals(gamePlayer.getSymbol())) {
                    win = false;
                    this.isWin = false;
                }

            }
            if (win) {
                this.isWin = true;
                this.isTie = false;
                this.setWinner(gamePlayer);
                return win;
            }

        }
        return win;

    }

    /**
     * Checks if the game has ended in a tie.
     * <p>
     * This method iterates through the game board to determine if all cells are filled
     * and no player has won. If the board is full and no win condition is met, the game
     * is marked as a tie.
     * </p>
     * <p>
     * If a tie is detected:
     * <ul>
     * <li>The {@code isTie} flag is set to {@code true}.</li>
     * <li>The {@code isWin} flag is set to {@code false}.</li>
     * <li>The winner is set to {@code null} using {@link #setWinner(GamePlayer)}.</li>
     * </ul>
     * </p>
     *
     * @return {@code true} if the game is a tie, {@code false} otherwise
     */
    public boolean checkTie() {
        boolean tie = true;
        for (int i = 0; i < field.length; i++) {
            for (int j = 0; j < field[i].length; j++) {
                if (field[i][j].isEmpty()) {
                    tie = false;
                    this.isTie = false;
                }
            }

        }
        if (tie) {
            this.isWin = false;
            this.isTie = true;
            this.setWinner(null);
        }

        return tie;

    }

    /**
     * Updates the state of the game after a move has been made.
     * <p>
     * This method performs the following actions:
     * <ul>
     * <li>Checks if the current player has won using {@link #checkWin(GamePlayer)}.</li>
     * <li>Checks if the game has ended in a tie using {@link #checkTie()}.</li>
     * <li>Sets the winner (if applicable) using {@link #setWinner(GamePlayer)}.</li>
     * <li>Adds the game to the session history using {@link Session#addGame(Game)}.</li>
     * <li>Triggers session result processing using {@link Session#returnResults()}.</li>
     * <li>Switches turns for the next move using {@link #setNewTurns()}.</li>
     * </ul>
     * </p>
     */
    public void updateGame() {

        if (this.checkWin(this.currentPlayer)) {
            this.setWinner(this.currentPlayer);
            this.session.addGame(this);
            this.session.returnResults();
        }

        else if (this.checkTie()) {
            this.setWinner(null);
            this.session.addGame(this);
            this.session.returnResults();
        }

        this.setNewTurns();

    }

}
