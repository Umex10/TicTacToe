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
import at.fhj.msd.util.game.board.BoardUtils;
import at.fhj.msd.util.game.countdown.Countdown;
import at.fhj.msd.util.game.countdown.CountdownListener;
import at.fhj.msd.util.game.gamestatus.ScoreUtils;
import at.fhj.msd.util.game.gamestatus.StatusCodes;
import at.fhj.msd.util.game.gamestatus.StatusManager;
import at.fhj.msd.util.game.gamestatus.StatusView;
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
public class Mode1 implements Initializable, InitializableWithData, Refresh, CountdownListener {

    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    private BoardUtils boardUtils;
    private Countdown countdown;
    private StatusCodes statusCodes;
    private StatusManager statusManager;

    private GameDetails details;

    private Thread sleepThread;
    private volatile boolean stopSleep = false;

    // To exchange the variables between Threads...
    private AtomicReference<Move> bestMoveRef = new AtomicReference<>();
    private Thread computeThread;
    private volatile boolean stopCompute = false;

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

    // ? <<<--->>> Initialization & Scene Management <<<--->>>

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
                countdown.cancelTime();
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
        this.countdown = new Countdown(this, lblTimer);
        this.boardUtils = new BoardUtils(this.btnArray);
        StatusView view = new StatusView(lblTurn, lblPlayerScore, lblRobotScore, lblTieScore, lblCurrentStreak,
                lblLongestStreak);
        this.statusCodes = new StatusCodes(client, null);
        this.statusManager = new StatusManager(client, session, boardUtils, statusCodes, view);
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
        System.out.println("Sending UPDATE_LIST");
        client.ask("UPDATE_LIST");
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
     * 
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

        String[][] boardState = this.boardUtils.makeStringArray();

        this.details = new GameDetails(boardState, this.session, cbDifficulties.getValue(), this.player, null);

        client.ask(this.details);

        this.details = (GameDetails) client.read();
        statusCodes.setGameID(this.details.gameID);
        Information whoStarts = (Information) client.read();

        if (whoStarts.action.equals("X_STARTS")) {

            ScoreUtils.setTurn(lblTurn, "It's X's turn");

        } else {

            ScoreUtils.setTurn(lblTurn, "It's O's turn");

            this.boardUtils.disableButtons();

            sleep(() -> {

                this.boardUtils.enableButtons();

            });

        }

        countdown.timer();
    }

    // ? <<<--->>> Game Flow & Main Actions <<<--->>>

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
    @Override
    public void update(ActionEvent event) {

        btnRestart.setDisable(false);
        cbDifficulties.setDisable(false);

        statusCodes.CurrentGameplayerRequest();

        GamePlayer currentPlayer = (GamePlayer) client.read();
        String currentSymbol = currentPlayer.getSymbol();

        // ? If timer was at 0 and nobody made a move
        if (event == null) {
            countdown.cancelTime();
            statusCodes.updateGameRequest();
            countdown.timer();
            statusCodes.CurrentGameplayerRequest();
            GamePlayer newCurrentPlayer = (GamePlayer) client.read();

            ScoreUtils.setTurn(lblTurn, "It's " + newCurrentPlayer.getSymbol() + "'s turn");

            if (newCurrentPlayer.getMoveStrategy() != null) {
                this.boardUtils.disableButtons();
                sleep(() -> {

                    this.boardUtils.enableButtons();

                });
            }

            return;
        }

        Button btn = (Button) event.getSource();
        int row = GridPane.getRowIndex(btn);
        int col = GridPane.getColumnIndex(btn);

        if (currentSymbol.equals("O")) {

            statusCodes.updateGameRequest();

            statusCodes.currentArrayRequest();
            String[][] array = (String[][]) client.read();
            this.boardUtils.updateButtonArray(array);

            statusManager.checkGameStatus("O");
        } else {

            MoveMessage moveMessage = new MoveMessage(this.details.gameID, "MOVE_PLAYER", row, col);

            client.ask(moveMessage);

            Information isMoveOk = (Information) client.read();

            String action = isMoveOk.action;

            if (action.equals("MOVE_NOT_OK")) {
                return;
            } else {

                statusCodes.updateGameRequest();

                statusCodes.currentArrayRequest();
                String[][] array = (String[][]) client.read();
                this.boardUtils.updateButtonArray(array);

                statusManager.checkGameStatus("X");
            }
        }

        countdown.cancelTime();

        statusCodes.winOrTieRequest();
        boolean isWin = (boolean) client.read();
        boolean isTie = (boolean) client.read();

        if (isWin || isTie) {

            countdown.cancelTime();
            return;
        }

        countdown.timer();

        // Asking for current Player again
        statusCodes.CurrentGameplayerRequest();
        GamePlayer newCurrentPlayer = (GamePlayer) client.read();

        ScoreUtils.setTurn(lblTurn, "It's " + newCurrentPlayer.getSymbol() + "'s turn");

        // Conduct robot move again!
        if (newCurrentPlayer.getMoveStrategy() != null) {
            this.boardUtils.disableButtons();
            sleep(() -> {

                this.boardUtils.enableButtons();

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

        this.boardUtils.enableButtons();
        countdown.cancelTime();
        stopCompute();
        stopSleep();

        statusCodes.winOrTieRequest();
        boolean isWin = (boolean) client.read();
        boolean isTie = (boolean) client.read();

        this.boardUtils.clearButtons();

        if (isWin || isTie) {

            statusCodes.restartGameRequest();
            if (event == null) {
                return;
            }
            initializeNewGame();

            return;
        }

        statusCodes.restartGameRequest();
        if (event == null) {
            return;
        }
        initializeNewGame();

    }

    // ? <<<--->>> Robot Move & Thread Management <<<--->>>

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

            }

            if (Thread.currentThread().isInterrupted() || stopSleep) {
                return;
            }

            Move bestMove = bestMoveRef.get();
            if (isGameActive) {

                Platform.runLater(() -> {
                    afterDelay.run();

                    this.boardUtils.fireButton(bestMove.r, bestMove.c);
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

}
