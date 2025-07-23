package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;

import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.dto.GameDetails;
import at.fhj.msd.game.dto.Information;
import at.fhj.msd.game.dto.Move;
import at.fhj.msd.game.dto.MoveMessage;
import at.fhj.msd.game.engine.GamePlayer;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.scenemanager.Refresh;
import at.fhj.msd.util.scenemanager.SceneManager;
import javafx.application.Platform;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;

import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;

/**
 * Controller class for the single-player game mode (Mode1).
 * 
 * This class manages the Tic Tac Toe gameplay against a robot.
 * It handles the game logic, UI interactions, countdown timer, and move
 * execution based on the selected difficulty.
 * 
 * The scene is shown after selecting a mode from the main menu and sets up
 * player data and session context via the {@code initData(...)} method.
 * 
 * This controller also manages asynchronous move computation, UI freezing
 * during
 * the robot's turn, and thread-safe communication between computation and UI.
 */
public class Mode1 implements Initializable, InitializableWithData, Refresh {

    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    private Thread countdownThread;
    private volatile boolean stopTimer = false;
    private Thread sleepThread;
    private volatile boolean stopSleep = false;

    // To exchange the variables between Threads...
    private AtomicReference<Move> bestMoveRef = new AtomicReference<>();
    private Thread computeThread;
    private volatile boolean stopCompute = false;

    private GameDetails details;

    private volatile boolean isGameActive = true;

    @FXML
    GridPane gpBoard;

    @FXML
    private Button btn00, btn01, btn02,
            btn10, btn11, btn12,
            btn20, btn21, btn22,
            btnRestart;

    private Button[][] btnArray = new Button[3][3];
    @FXML
    private Label lblPlayer, lblPlayerScore, lblTieScore,
            lblRobotScore,
            lblCurrentStreak, lblLongestStreak, lblTurn,
            lblTimer;

    @FXML
    private ChoiceBox<String> cbDifficulties;

    //? <<<--->>> Initialization & Scene Management <<<--->>>

    /**
     * Initializes the controller when mode1.fxml is loaded.
     * <p>
     * This method sets initial UI values such as scores and streaks to zero.
     * It creates a 2D array of buttons representing the Tic Tac Toe game board,
     * matching the layout defined in SceneBuilder.
     * The difficulty ComboBox is populated with difficulty levels ("Easy",
     * "Medium", "Hard")
     * and defaults to "Easy".
     * When the difficulty selection changes, a new game is automatically started,
     * stopping any running timers or threads to ensure clean restarts.
     * </p>
     *
     * @param location  the location used to resolve relative paths for the root
     *                  object, may be null
     * @param resources the resources used to localize the root object, may be null
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        lblTieScore.setText("0");

        lblRobotScore.setText("0");

        lblCurrentStreak.setText("0");
        lblLongestStreak.setText("0");

        btnArray[0][0] = btn00;
        btnArray[0][1] = btn01;
        btnArray[0][2] = btn02;

        btnArray[1][0] = btn10;
        btnArray[1][1] = btn11;
        btnArray[1][2] = btn12;

        btnArray[2][0] = btn20;
        btnArray[2][1] = btn21;
        btnArray[2][2] = btn22;

        cbDifficulties.getItems().addAll("Easy", "Medium", "Hard");
        cbDifficulties.setValue("Easy");

        cbDifficulties.valueProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                cancelTime();
                stopCompute();
                stopSleep();

                restartGame(new ActionEvent()); // method witout meaning!

            }

        });

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void initData(Client client, Player player, Session session, SceneManager sceneManager) {
        this.client = client;
        this.player = player;
        this.session = session;
        this.sceneManager = sceneManager;

        lblPlayer.setText(player.getName() + " (X)");
        lblPlayerScore.setText("0");

        initializeNewGame();

    }

    /**
     * Switches the current scene to the main menu view.
     * <p>
     * Stops the current game, resets initialization flag, restarts the game state,
     * and requests an update from the server before switching scenes.
     * Uses {@link SceneManager} to handle the transition and layout setup.
     *
     * @param event the mouse event that triggered the switch
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToMenu(MouseEvent event) throws IOException {
        restartGame(null);
        client.ask("UPDATE_list");
        sceneManager.switchTo("/layouts/menu.fxml", "/styles/menu.css", 600, 450);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void callInitializeNewGame() {
        initializeNewGame();
    }

    /**
     * Initializes a new round of the Tic Tac Toe game using the current button
     * layout.
     * <p>
     * This method:
     * <ul>
     * <li>Creates a new {@link GameDetails} object using the current board state,
     * difficulty, session, and player.</li>
     * <li>Sends the game request to the server via {@code client.ask()}.</li>
     * <li>Determines which player starts (X or O) based on the server's
     * response.</li>
     * <li>Disables the buttons if the robot starts and initiates its first move
     * after a 3-second delay using {@link #sleep(Runnable)}.</li>
     * <li>Starts a countdown timer using {@link #timer()}.</li>
     * </ul>
     * The robot (symbol "O") always moves asynchronously and first when selected.
     * The difficulty is retrieved from the {@code ChoiceBox} and used to inform
     * server logic.
     */
    public void initializeNewGame() {
        client.ask("Mode1");

        isGameActive = true;

        btnRestart.setDisable(true);
        cbDifficulties.setDisable(true);

        String[][] boardState = makeStringArray(this.btnArray);

        this.details = new GameDetails(boardState, this.session, cbDifficulties.getValue(), this.player, null);

        client.ask(this.details);

        this.details = (GameDetails) client.read();
        Information whoStarts = (Information) client.read();

        if (whoStarts.action.equals("X_STARTS")) {

            lblTurn.setText("It's X's turn");

        } else {

            lblTurn.setText("It's O's turn");

            disableButtons();

            sleep(() -> {

                enableButtons();

            });

        }

        timer();
    }

    //? <<<--->>> Game Flow & Main Actions <<<--->>>

     /**
     * Updates the game state after a player's move, regardless of whether a symbol
     * was placed.
     * <p>
     * This method manages the game flow by:
     * <ul>
     * <li>Handling user input (if applicable)</li>
     * <li>Updating the board via the server</li>
     * <li>Switching the turn</li>
     * <li>Restarting or stopping the countdown timer</li>
     * <li>Triggering a robot move if necessary</li>
     * </ul>
     *
     * <p>
     * If {@code event} is {@code null}, it means the update was triggered without a
     * direct player action
     * (e.g., time expired). In this case, the method updates the game state and
     * triggers a robot move
     * if applicable.
     * </p>
     *
     * <p>
     * If {@code event} is non-null, the method attempts to process the player's
     * move:
     * <ul>
     * <li>Retrieves the current player and their symbol</li>
     * <li>Extracts the clicked button’s position</li>
     * <li>Sends the move to the backend and updates the board</li>
     * <li>Performs win or tie checks</li>
     * </ul>
     * If the move was invalid (e.g., the cell was already filled), the method exits
     * early.
     * </p>
     *
     * <p>
     * After updating the board, the method checks for a win or tie. If the game is
     * over,
     * it stops the timer and exits. Otherwise, it starts a new timer and prepares
     * the next move.
     * If the new player is a robot, it triggers a delayed move via
     * {@link #sleep(Runnable)}.
     * </p>
     *
     * @param event the {@link ActionEvent} from a button click; can be {@code null}
     *              if triggered by timeout or internal call
     */
    public void update(ActionEvent event) {

        btnRestart.setDisable(false);
        cbDifficulties.setDisable(false);

        Information getPlayer = new Information(this.details.gameID, "GET_CURRENT_GAMEPLAYER");

        client.ask(getPlayer);

        GamePlayer currentPlayer = (GamePlayer) client.read();
        String currentSymbol = currentPlayer.getSymbol();

        // ? If timer was at 0 and nobody made a move
        if (event == null) {
            cancelTime();
            Information updateGame = new Information(this.details.gameID, "UPDATE_GAME");
            client.ask(updateGame);
            timer();
            client.ask(getPlayer);
            GamePlayer newCurrentPlayer = (GamePlayer) client.read();

            lblTurn.setText("It's " + newCurrentPlayer.getSymbol() + "'s turn");

            if (newCurrentPlayer.getMoveStrategy() != null) {
                disableButtons();
                sleep(() -> {

                    enableButtons();

                });
            }

            return;
        }

        Button btn = (Button) event.getSource();
        int row = GridPane.getRowIndex(btn);
        int col = GridPane.getColumnIndex(btn);

        Information getArray = new Information(this.details.gameID, "GET_CURRENT_ARRAY");

        if (currentSymbol.equals("O")) {

            Information updateGame = new Information(this.details.gameID, "UPDATE_GAME");
            client.ask(updateGame);

            client.ask(getArray);
            String[][] array = (String[][]) client.read();
            makeButtonArray(array);

            checkGameStatus("O");
        } else {

            MoveMessage moveMessage = new MoveMessage(this.details.gameID, "MOVE_PLAYER", row, col);

            client.ask(moveMessage);

            Information isMoveOk = (Information) client.read();

            String action = isMoveOk.action;

            if (action.equals("MOVE_NOT_OK")) {
                return;
            } else {

                Information updateGame = new Information(this.details.gameID, "UPDATE_GAME");
                client.ask(updateGame);

                client.ask(getArray);
                String[][] array = (String[][]) client.read();
                makeButtonArray(array);

                checkGameStatus("X");
            }
        }

        cancelTime();

        Information winOrTie = new Information(this.details.gameID, "GET_WIN_TIE_STATUS");

        client.ask(winOrTie);
        boolean isWin = (boolean) client.read();
        boolean isTie = (boolean) client.read();

        if (isWin || isTie) {

            cancelTime();
            return;
        }

        timer();

        // Asking for current Player again
        client.ask(getPlayer);
        GamePlayer gamePlayer2 = (GamePlayer) client.read();

        lblTurn.setText("It's " + gamePlayer2.getSymbol() + "'s turn");

        // Conduct robot move again!
        if (gamePlayer2.getMoveStrategy() != null) {
            disableButtons();
            sleep(() -> {

                enableButtons();

            });
        }

    }

    /**
     * Handles the logic for restarting the game when the "Restart" button is
     * clicked.
     * <p>
     * This method performs the following steps:
     * <ol>
     * <li>Re-enables all buttons on the game board to allow further
     * interaction.</li>
     * <li>Stops any running timers, background computations, or delays to ensure
     * a clean reset of the game state.</li>
     * <li>Checks whether the current game has finished — either by a win or a tie:
     * <ul>
     * <li>If the game has ended (win or tie), the board is cleared and a completely
     * new game is initialized. The current game state can also be saved to the
     * session
     * if desired (currently only reset behavior is implemented).</li>
     * <li>If the game is still ongoing, the board is cleared without saving the
     * current
     * game, and a new game is initialized.</li>
     * </ul>
     * </li>
     * </ol>
     * <p>
     * The board is reset by clearing all text from the game buttons (i.e. removing
     * X/O symbols).
     * The {@code initializeNewGame()} method is then called to reset all internal
     * state and
     * prepare for a new round.
     * 
     * @param event the event triggered by clicking the "Restart" button
     */
    public void restartGame(ActionEvent event) {

        isGameActive = false;

        enableButtons();
        cancelTime();
        stopCompute();
        stopSleep();

        Information info = new Information(this.details.gameID, "RESTART_GAME");

        Information winOrTie = new Information(this.details.gameID, "GET_WIN_TIE_STATUS");

        client.ask(winOrTie);
        boolean isWin = (boolean) client.read();
        boolean isTie = (boolean) client.read();

        if (isWin || isTie) {

            for (int i = 0; i < btnArray.length; i++) {
                for (int j = 0; j < btnArray[i].length; j++) {

                    btnArray[i][j].setText("");
                }
            }

            client.ask(info);
            if (event == null) {
                return;
            }
            initializeNewGame();

            return;
        }

        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setText("");
            }
        }

        client.ask(info);
        if (event == null) {
            return;
        }
        initializeNewGame();

    }

    //? <<<--->>> Robot Move & Thread Management <<<--->>>

    /**
     * Simulates a 3-second delay before the robot (O) makes its move.
     * <p>
     * The method disables user interaction temporarily and runs two asynchronous
     * tasks:
     * <ol>
     * <li>Starts the robot move computation in a background thread using
     * {@link #compute()}.</li>
     * <li>Waits for 3 seconds, then executes the best move (as computed) on the
     * JavaFX Application Thread.</li>
     * </ol>
     * After the delay, the provided {@code afterDelay} Runnable is executed,
     * typically to re-enable the UI.
     * <p>
     * The computed move is retrieved via {@link AtomicReference} from
     * {@code bestMoveRef} and fired as if clicked.
     *
     * @param afterDelay Runnable to execute on the UI thread after the robot's
     *                   delay ends,
     *                   typically used to re-enable buttons or UI.
     */
    public void sleep(Runnable afterDelay) {

        stopSleep = false;

        compute();
        sleepThread = new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {

                System.out.println("The Sleeping thread was interrupted...");

            }

            if (Thread.currentThread().isInterrupted() || stopSleep) {
                return;
            }

            Move bestMove = bestMoveRef.get();
            if (isGameActive) {

                Platform.runLater(() -> {
                    afterDelay.run();

                    this.btnArray[bestMove.r][bestMove.c].fire();
                });
            }
        });

        sleepThread.start();

    }

    /**
     * Stops the sleep thread responsible for simulating the robot's delay.
     * <p>
     * This method:
     * <ul>
     * <li>Sets the {@code stopSleep} flag to {@code true}, which is checked within
     * the sleep thread.</li>
     * <li>Interrupts the thread (if active), waking it if it is sleeping.</li>
     * </ul>
     * Ensures that the UI does not wait unnecessarily if the game is restarted or
     * ended prematurely.
     */
    public void stopSleep() {
        stopSleep = true;
        if (sleepThread != null) {
            sleepThread.interrupt();
        }
    }

    /**
     * Computes the robot's best move asynchronously in a background thread.
     * <p>
     * Sends a {@link MoveMessage} to the backend to request the robot's move based
     * on the current game state.
     * The result is received from the server and stored in {@code bestMoveRef} for
     * later use by the UI thread.
     * </p>
     * <p>
     * The computation can be interrupted early by calling {@link #stopCompute()},
     * which sets a stop flag
     * and interrupts the thread.
     * </p>
     */
    public void compute() {
        stopCompute = false;

        computeThread = new Thread(() -> {

            if (Thread.currentThread().isInterrupted() || stopCompute) {
                return;
            }

            try {

                MoveMessage moveMessage = new MoveMessage(this.details.gameID, "MOVE_ROBOT", -1, -1);
                client.ask(moveMessage);
                Move bestMove = (Move) client.read();
                bestMoveRef.set(bestMove); // wrapper
            } catch (Exception e) {
               e.printStackTrace();
            }

        });

        computeThread.start();

    }

    /**
     * Stops the computation thread if running, interrupting the robot's move
     * calculation early.
     */
    public void stopCompute() {
        stopCompute = true;
        if (computeThread != null) {
            computeThread.interrupt();
        }
    }

    
//? <<<--->>> Timer & Countdown Management <<<--->>>

    /**
     * Starts a countdown timer from 10 to 0, updating the UI label every second.
     * <p>
     * The timer runs on a separate thread to avoid blocking the JavaFX Application
     * Thread, ensuring the UI remains responsive during the countdown.
     * </p>
     * <p>
     * A volatile boolean member variable {@code stopTimer} is used to safely
     * communicate between threads whether the timer should stop prematurely. The
     * {@code volatile} keyword guarantees that changes to this variable are
     * immediately visible to all threads, preventing cached or stale values being
     * used.
     * </p>
     * <p>
     * Inside the timer thread, a for-loop counts down from 10 to 0.
     * Each iteration first checks if the thread was interrupted or if
     * {@code stopTimer} was set to true, in which case the timer stops early by
     * returning from the method.
     * </p>
     * <p>
     * To update the UI safely from the background thread,
     * {@code Platform.runLater()} is used.
     * Because the lambda expression captures the loop variable, a final copy
     * {@code current} is created to avoid issues with variable mutation in the
     * lambda's closure.
     * </p>
     * <p>
     * When the countdown reaches 0, the {@code update(null)} method is called,
     * which can be used to handle the case where the current player failed to make
     * a move before time ran out.
     * </p>
     * <p>
     * After updating the UI, the thread sleeps for 1 second (1000 ms) to create the
     * delay between each countdown step.
     * </p>
     * <p>
     * If the sleep is interrupted, the exception is caught, logged, and the thread
     * exits, stopping the timer.
     * </p>
     * <p>
     * This timer can be cleanly stopped at any time by calling
     * {@link #cancelTime()},
     * which uses both a volatile stop flag and thread interruption to stop
     * promptly and safely.
     * </p>
     */
    public void timer() {

        stopTimer = false;

        countdownThread = new Thread(() -> {
            for (int i = 10; i >= 0; i--) {
                if (Thread.currentThread().isInterrupted() || stopTimer) {
                    return;
                }
                final int current = i;
                Platform.runLater(() -> {

                    lblTimer.setText(Integer.toString(current));

                    if (current == 0) {

                        update(null);
                    }
                });
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    return;
                }
            }
        });
        countdownThread.start();

    }

    /**
     * Stops the running countdown timer.
     * 
     * This is done in two steps:
     * 1. The volatile boolean flag {@code stopTimer} is set to true.
     * This acts as a "stop signal" or "flag" to notify the timer thread
     * that it should stop running. Because the variable is volatile,
     * any change to it is immediately visible to all threads, ensuring
     * that the timer thread reads the updated value from main memory
     * rather than from a cached copy.
     * 
     * Note: Setting this flag alone does not wake the thread if it is currently
     * sleeping (e.g., inside {@code Thread.sleep()}). The thread will only
     * stop after waking up naturally and checking the flag.
     * 
     * 2. If the timer thread (countdownThread) is still running, it is also
     * interrupted using {@code interrupt()}. This is important because
     * the timer thread spends most of its time sleeping (via
     * {@code Thread.sleep()}).
     * When a thread is sleeping, it is blocked and cannot immediately check
     * the stop flag. By calling {@code interrupt()}, the sleeping thread is
     * "woken up" prematurely by causing {@code Thread.sleep()} to throw
     * an {@code InterruptedException}. This allows the timer thread to quickly
     * exit its sleep, check the stop flag, and terminate without waiting
     * for the sleep duration to finish naturally.
     * 
     * Together, setting the volatile flag and interrupting the thread ensure
     * that the timer stops both reliably and promptly.
     */
    public void cancelTime() {
        stopTimer = true;
        if (countdownThread != null) {
            countdownThread.interrupt();
        }
    }


    //? <<<--->>> Board & UI Utilities <<<--->>>

    /**
     * Converts a 2D array of {@link Button} objects into a 2D array of their text
     * values.
     *
     * @param btnArray the button array representing the game board
     * @return a 3x3 string array containing the current board state
     */
    public String[][] makeStringArray(Button[][] btnArray) {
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
    public void makeButtonArray(String[][] boardState) {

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

    //? <<<--->>> Game Status & Leaderboard Updates <<<--->>>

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

        enableButtons(); // To ensure that game.checkWin() works properly
        Information winOrTie = new Information(this.details.gameID, "GET_WIN_TIE_STATUS");

        client.ask(winOrTie);

        boolean isWin = (boolean) client.read();
        boolean isTie = (boolean) client.read();

        if (isWin) {

            Information sendPlayer = new Information(this.details.gameID, "GET_WINNER");
            client.ask(sendPlayer);

            String currentPlayer = (String) client.read();

            Information leaderboard = new Information(this.details.gameID, "UPDATE_LEADERBOARD_WIN");
            client.ask(leaderboard);

            lblTurn.setText("Game Finished! " + currentPlayer + " has WON!");
            disableButtons();

            setScoreOnRightLabel(currentSymbol);

            session.addToStreak(currentSymbol);

            updateStreaks(currentSymbol);

            return;

        }

        if (isTie) {

            Information leaderboard = new Information(this.details.gameID, "UPDATE_LEADERBOARD_TIE");
            client.ask(leaderboard);

            lblTurn.setText("Game Finished! It's a TIE!");
            disableButtons();
            setScore(lblTieScore);

            String cleanCurrentStreak = makeCleanScore(lblCurrentStreak.getText());
            String cleanLongestStreak = makeCleanScore(lblLongestStreak.getText());

            checkCases(currentSymbol, cleanCurrentStreak, cleanLongestStreak);

            lblCurrentStreak.setText("0");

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

            setScore(lblCurrentStreak);
            String score = lblCurrentStreak.getText();

            lblCurrentStreak.setText(String.format("By %s: %s", currentSymbol, score));
        } else {

            String cleanCurrentStreak = makeCleanScore(lblCurrentStreak.getText());
            String cleanLongestStreak = makeCleanScore(lblLongestStreak.getText());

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

                lblCurrentStreak.setText(String.format("By %s: %s", "X", "1"));

            } else {

                lblCurrentStreak.setText(String.format("By %s: %s", "O", "1"));

            }

            session.clearStreak();
            session.addToStreak(currentSymbol);

        } else if (Integer.parseInt(cleanCurrentStreak) > Integer.parseInt(cleanLongestStreak)) {

            if (currentSymbol.equals("X")) {

                lblCurrentStreak.setText(String.format("By %s: %s", "X", "1"));
                lblLongestStreak.setText(String.format("By %s: %s", "O", cleanCurrentStreak));

            } else {

                lblCurrentStreak.setText(String.format("By %s: %s", "O", "1"));
                lblLongestStreak.setText(String.format("By %s: %s", "X", cleanCurrentStreak));
            }

            session.clearStreak();

            session.addToStreak(currentSymbol);

        } else {

            session.clearStreak();

            session.addToStreak(currentSymbol);

            String wholeCurrentStreak = lblCurrentStreak.getText();
            String wholeLongestStreak = lblLongestStreak.getText();

            if (currentSymbol.equals("X")) {

                lblCurrentStreak.setText(String.format("By %s: %s", "X", "1"));
            } else {

                lblCurrentStreak.setText(String.format("By %s: %s", "O", "1"));
            }

            if (wholeCurrentStreak.equals(wholeLongestStreak)) {
                return;
            }

            lblLongestStreak.setText(String.format("By %s, %s: %s", "X", "O", cleanLongestStreak));

        }
    }

    //? <<<--->>> Score & Label Utilities <<<--->>>

    /**
     * Increments the numeric score displayed in the given label by 1.
     * <p>
     * This is typically called when a player wins or when a tie occurs
     *
     * @param lblScore the label whose score text should be updated (e.g. "Score:
     *                 3")
     */
    public void setScore(Label lblScore) {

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
    public String makeCleanScore(String score) {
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
    public String makeCleanSymbol(String score) {
        return score.replaceAll("[^XO]", "");
    }

    public void setScoreOnRightLabel(String currentSymbol) {
        if (currentSymbol.equals("X")) {
            setScore(lblPlayerScore);
        } else {
            setScore(lblRobotScore);
        }
    }

}
