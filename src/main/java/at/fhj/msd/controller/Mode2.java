package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.dto.GameDetails;
import at.fhj.msd.game.dto.Information;

import at.fhj.msd.game.dto.MoveMessage;
import at.fhj.msd.game.engine.GamePlayer;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.game.board.BoardUtils;
import at.fhj.msd.util.game.countdown.Countdown;
import at.fhj.msd.util.game.countdown.CountdownListener;
import at.fhj.msd.util.game.gamestatus.StatusCodes;
import at.fhj.msd.util.game.gamestatus.StatusManager;
import at.fhj.msd.util.game.gamestatus.StatusView;
import at.fhj.msd.util.scenemanager.Refresh;
import at.fhj.msd.util.scenemanager.SceneManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;

import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;

public class Mode2 implements Initializable, InitializableWithData, Refresh, CountdownListener {
    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    private BoardUtils boardUtils;
    private Countdown countdown;
    private StatusCodes statusCodes;
    private StatusManager statusManager;


    private GameDetails details;

    @FXML
    GridPane gpBoard;

    @FXML
    private Button btn00, btn01, btn02,
            btn10, btn11, btn12,
            btn20, btn21, btn22,
            btnRestart;

    private Button[][] btnArray = new Button[3][3];
    @FXML
    private Label lblPlayer, lblLocalPlayer, lblPlayerScore, lblTieScore,
            lblLocalPlayerScore,
            lblCurrentStreak, lblLongestStreak, lblTurn,
            lblTimer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        lblTieScore.setText("0");

        lblLocalPlayerScore.setText("0");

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

    }

    @Override
    public void initData(Client client, Player player, Session session, SceneManager sceneManager) {
        this.client = client;
        this.player = player;
        this.session = session;
        this.sceneManager = sceneManager;
        this.countdown = new Countdown(this, lblTimer);
        this.boardUtils = new BoardUtils(this.btnArray);
        StatusView view = new StatusView(lblTurn, lblPlayerScore, lblLocalPlayerScore, lblTieScore, lblCurrentStreak,lblLongestStreak);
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

    public void createLocalPlayer() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Player name");
        dialog.setHeaderText("Player 2");
        dialog.setContentText("Please enter your name:");

        Optional<String> result = dialog.showAndWait();

        String localPlayerName = result.filter(name -> !name.trim().isEmpty()).orElse("Player 2");
        lblLocalPlayer.setText(localPlayerName + " (O)");
        lblLocalPlayerScore.setText("0");
        client.ask(localPlayerName);
    }

    public void emptyLocalPlayerName(ActionEvent event) {
         lblLocalPlayer.setText("");
         restartGame(null);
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
        client.ask("Mode2");

        if (lblLocalPlayer.getText().equals("Label") || lblLocalPlayer.getText().isEmpty()) {
            createLocalPlayer();
        } else {
            client.ask(lblLocalPlayer.getText());
        }

        btnRestart.setDisable(true);

        String[][] boardState = this.boardUtils.makeStringArray();

        this.details = new GameDetails(boardState, this.session, null, this.player, null);

        client.ask(this.details);

        this.details = (GameDetails) client.read();
        statusCodes.setGameID(this.details.gameID);
        Information whoStarts = (Information) client.read();

        if (whoStarts.action.equals("X_STARTS")) {

            lblTurn.setText("It's X's turn");

        } else {

            lblTurn.setText("It's O's turn");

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

            lblTurn.setText("It's " + newCurrentPlayer.getSymbol() + "'s turn");

            return;
        }

        Button btn = (Button) event.getSource();
        int row = GridPane.getRowIndex(btn);
        int col = GridPane.getColumnIndex(btn);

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

            statusManager.checkGameStatus(currentSymbol);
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
        ;

        // Asking for current Player again
        statusCodes.CurrentGameplayerRequest();
        GamePlayer newCurrentPlayer = (GamePlayer) client.read();

        lblTurn.setText("It's " + newCurrentPlayer.getSymbol() + "'s turn");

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

        this.boardUtils.enableButtons();
        countdown.cancelTime();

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

}
