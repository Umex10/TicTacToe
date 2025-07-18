package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;

import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.EasyMove;
import at.fhj.msd.game.Game;
import at.fhj.msd.game.GamePlayer;
import at.fhj.msd.game.HardMove;
import at.fhj.msd.game.MediumMove;
import at.fhj.msd.game.Move;
import at.fhj.msd.game.MoveStrategy;
import at.fhj.msd.game.Session;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.SceneManager;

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
public class Mode1 implements Initializable, InitializableWithData {

    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    private MoveStrategy moveStrategy;
    private Game game;
    private Thread countdownThread;
    private volatile boolean stopTimer = false;
    private Thread sleepThread;
    private volatile boolean stopSleep = false;

    // To exchange the variables between Threads...
    private AtomicReference<Move> bestMoveRef = new AtomicReference<>();
    private Thread computeThread;
    private volatile boolean stopCompute = false;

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
                stopTimer();
                stopCompute();
                stopSleep();

                restartGame(null);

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
     * Usually called after a user action like clicking a button.
     * The {@link SceneManager} handles the scene transition and layout setup.
     *
     * @param event the mouse event that triggered the switch
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToMenu(MouseEvent event) throws IOException {

        sceneManager.switchTo("/layouts/menu.fxml", "/styles/menu.css", 600, 350);
    }

    /**
     * Initializes a new Tic Tac Toe game using the current button array.
     * Adding always new game to same session.
     * <p>
     * The game randomly determines which player starts by calling
     * {@code game.start()}.
     * If the result is 0, the human player (X) starts; otherwise, the Roboter (O)
     * starts.
     * The Roboter always plays with the symbol O, while the human player uses X.
     * </p>
     * 
     * <p>
     * The move strategy is set according to the difficulty ComboBox selection:
     * "Easy", "Medium", or "Hard".
     * When the Roboter starts, the buttons for the human player are disabled to
     * indicate
     * it's not their turn.
     * The Roboter makes its first move asynchronously via a lambda function passed
     * to the
     * {@code sleep} method.
     * </p>
     * 
     * <p>
     * A timer is started to track the game's progress.
     * </p>
     */
    public void initializeNewGame() {

        System.out.println("Initializing new game...");

        game = new Game(this.btnArray);
        game.setSession(this.session);

        if (cbDifficulties.getValue().equals("Easy")) {

            MoveStrategy easyMove = new EasyMove();
            this.moveStrategy = easyMove;
        } else if (cbDifficulties.getValue().equals("Medium")) {
            MoveStrategy mediumMove = new MediumMove();
            this.moveStrategy = mediumMove;
        } else {
            MoveStrategy hardMove = new HardMove();
            this.moveStrategy = hardMove;
        }

        if (game.start() == 0) {
            GamePlayer gamePlayer1 = new GamePlayer(this.player, "X", null, true);

            GamePlayer gamePlayer2 = new GamePlayer(null, "O", this.moveStrategy, false);

            game.setGamePlayer(gamePlayer1, gamePlayer2);
            game.currentPlayer = gamePlayer1;
            lblTurn.setText("It's X's turn");

        } else {
            GamePlayer gamePlayer1 = new GamePlayer(this.player, "X", null, false);

            GamePlayer gamePlayer2 = new GamePlayer(null, "O", this.moveStrategy, true);

            game.setGamePlayer(gamePlayer1, gamePlayer2);

            game.currentPlayer = gamePlayer2;
            lblTurn.setText("It's O's turn");

            disableButtons();

            sleep(() -> {

                enableButtons();

            }, this.moveStrategy);

        }
        timer();
    }

    /**
     * Simulates a UI freeze for the robot's turn by disabling buttons for 3
     * seconds.
     * <p>
     * Runs on a separate thread to keep the UI responsive, but visually disables
     * user input.
     * After the delay, executes the robot's move asynchronously on the JavaFX
     * Application Thread.
     * </p>
     * <p>
     * This method also triggers the computation of the robot's best move in a
     * background thread,
     * storing it thread-safely in {@code bestMoveRef}.
     * </p>
     * 
     * @param afterDelay   Runnable containing UI updates to be executed on the
     *                     JavaFX Application Thread after the delay,
     *                     such as enabling buttons.
     * @param moveStrategy The robot's move strategy to perform the move.
     */
    public void sleep(Runnable afterDelay, MoveStrategy moveStrategy) {

        stopSleep = false;
        System.out.println("Simulating UI freeze with new thread... Starting new thread...");

        compute();
        sleepThread = new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {

                System.out.println();

            }

            if (Thread.currentThread().isInterrupted() || stopSleep) {
                return;
            }

            Move bestMove = bestMoveRef.get();
            Platform.runLater(() -> {
                afterDelay.run();
                this.btnArray[bestMove.r][bestMove.c].fire();
            });

        });
        sleepThread.start();

    }

    /**
     * Stops the sleep thread if running, interrupting the UI freeze simulation
     * early.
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
     * Reads the current board state from the buttons' texts and uses the configured
     * {@code moveStrategy} to calculate the move.
     * Stores the result in a thread-safe AtomicReference for later use by UI
     * thread.
     * </p>
     * <p>
     * The computation can be stopped by calling {@link #stopCompute()} to interrupt
     * the thread.
     * </p>
     */
    public void compute() {
        stopCompute = false;

        computeThread = new Thread(() -> {

            if (Thread.currentThread().isInterrupted() || stopCompute) {
                return;
            }

            try {
                String[][] boardState = new String[3][3];
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        boardState[r][c] = btnArray[r][c].getText();
                    }
                }
                Move bestMove = this.moveStrategy.makeMove(boardState);
                bestMoveRef.set(bestMove); // wrapper
            } catch (Exception e) {
                System.out.println();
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
     * {@link #stopTimer()},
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
                    System.out.println();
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
    public void stopTimer() {
        stopTimer = true;
        if (countdownThread != null) {
            countdownThread.interrupt();
        }
    }

    /**
     * This method is always called after a player's move — whether a symbol was
     * placed or not.
     * Its main purpose is to manage the turn switch, update the game state, and
     * handle
     * the game flow (win/tie checks, timer, and possible bot response).
     * <p>
     * The method starts by storing the current player in a local {@code GamePlayer}
     * variable,
     * and retrieving that player's symbol. This is necessary because
     * {@code game.updateGame()}
     * will internally switch the turn, and we still need to reference the
     * *previous* player
     * later in this method.
     * <p>
     * If the {@code event} is not {@code null}, it means the player clicked a
     * button (i.e. made a move).
     * In that case, the button is checked to ensure it is empty. If it's already
     * filled,
     * the method returns early and prints a warning.
     * Otherwise, the current player's symbol is set on that button.
     * <p>
     * The method then proceeds to update the game state by calling
     * {@code game.updateGame()},
     * which:
     * <ul>
     * <li>Checks if the current player has won</li>
     * <li>Checks for a tie</li>
     * <li>Switches the turn to the next player</li>
     * </ul>
     * <p>
     * Afterwards, {@code checkGameStatus()} updates any related UI elements
     * (labels, etc.),
     * and the timer is stopped.
     * <p>
     * If the game has ended (either by win or tie), the method returns early,
     * ensuring that the timer remains stopped at the last second.
     * Otherwise, the timer is restarted and the turn label is updated.
     * <p>
     * Finally, we check if the player who just moved was a robot (i.e. has a move
     * strategy).
     * If the strategy is {@code null}, it means a human made the move.
     * In that case, buttons are temporarily disabled, and a delayed lambda function
     * (via {@code sleep()})
     * is called to re-enable them, simulating the robot's response time.
     *
     * @param event the {@code ActionEvent} triggered by the user's button click;
     *              can be {@code null}
     */
    public void update(ActionEvent event) {

        GamePlayer gamePlayer = game.currentPlayer;
        String currentSymbol = game.currentPlayer.getSymbol();
        System.out.println("Current Symbol: " + currentSymbol);
        System.out.println("Looking if event is null");

        if (event != null) {
            System.out.println("Event is not null");
            Button btn = (Button) event.getSource();

            System.out.println("Lookign if the button is empty...");

            if (!btn.getText().isEmpty()) {
                System.out.println("There is already a symbol set");
                return;
            }

            System.out.println("Button is empty. Setting symbol now...");

            btn.setText(currentSymbol);
        }

        System.out.println("Updating state of the game...");
        game.updateGame();
        System.out.println("Switched turns");
        System.out.println("Current player after updateGame(): " + game.currentPlayer.getSymbol());
        System.out.println("Updating labels accordingly...");
        checkGameStatus(currentSymbol);
        System.out.println("Stopp timer");
        stopTimer();

        System.out.println("Looking if game was won or tie");
        System.out.println("Checking if the game was won or it is a tie. will the timer be stopped?");
        if (game.isWin == true || game.isTie == true) {
            System.out.println("Game won or tie!");
            System.out.println(game.isTie);
            System.out.println(game.isWin);
            stopTimer();
            return;
        }

        System.out.println("Starting timer");
        timer();
        System.out.println("Setting new Turn label");
        lblTurn.setText("It's " + game.currentPlayer.getSymbol() + "'s turn");

        if (gamePlayer.getMoveStrategy() == null) {
            disableButtons();
            sleep(() -> {

                enableButtons();

            }, this.moveStrategy);
        }

        System.out.println("update method finished!");
    }

    /**
     * Disables all buttons in the game grid.
     * <p>
     * Iterates over the two-dimensional button array {@code btnArray} and sets each
     * button
     * to disabled. This prevents user interaction, e.g. while waiting for the bot
     * or after the game has ended.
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
     */
    public void enableButtons() {
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setDisable(false);
            }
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

        enableButtons();
        stopTimer();
        stopCompute();
        stopSleep();

        if (game.isWin == true || game.isTie == true) {
            System.out.println("Current game status is either a win by X or O e.g. a Tie!");
            for (int i = 0; i < btnArray.length; i++) {
                for (int j = 0; j < btnArray[i].length; j++) {

                    btnArray[i][j].setText("");
                }
            }

            initializeNewGame();

            return;
        }

        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setText("");
            }
        }

        System.out.println("---------------------------------------------------------------");
        initializeNewGame();

    }

    /**
     * Called after a symbol is placed into the game.
     * Determines whether the game has a winner, a tie, or is still ongoing.
     *
     * If a winner is found:
     * - Sets the winner in the game instance.
     * - Disables the game buttons.
     * - Updates the score label for the winner.
     * - Adds the current symbol to the ongoing streak.
     * - Calls updateStreaks() to manage the current and longest streaks.
     *
     * If a tie is found:
     * - Sets the winner as "TIE".
     * - Prints a message indicating a tie.
     * - Disables the game buttons.
     * - Updates the tie score label.
     * - Extracts numerical streak values from the labels.
     * - Calls checkCases() with the current symbol and both streaks.
     * - Resets the current streak label.
     * - Clears the current streak list.
     * 
     * @param currentSymbol The symbol ("X" or "O") that was last played.
     */

    public void checkGameStatus(String currentSymbol) {

        enableButtons(); // To ensure that game.checkWin() works properly
        if (game.isWin) {

            lblTurn.setText("Game Finished! " + game.getWinner().getSymbol() + " has WON!");
            disableButtons();

            setScoreOnRightLabel(currentSymbol);

            session.addToStreak(currentSymbol);
            session.getStreak();

            updateStreaks(currentSymbol);

            return;

        }

        if (game.isTie) {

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
