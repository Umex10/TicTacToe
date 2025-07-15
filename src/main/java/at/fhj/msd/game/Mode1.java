package at.fhj.msd.game;

import java.io.IOException;
import java.net.URL;

import java.text.ChoiceFormat;
import java.util.EventListener;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

import at.fhj.msd.client.Client;
import at.fhj.msd.controller.Menu;
import at.fhj.msd.controller.SignUp;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.SceneManager;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener.Change;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;

import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class Mode1 implements Initializable, InitializableWithData {

    private Client client;
    private Player player;
    private Session session;
    private MoveStrategy moveStrategy;
    private Parent menuRoot;

    private SceneManager sceneManager;

    public void setClient(Client client) {
        this.client = client;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    private Parent root;
    private Stage stage;
    private Scene scene;
    private Game game;
    private Thread countdownThread;
    private volatile boolean stopTimer = false;

    @FXML
    GridPane gpBoard;

    @FXML
    private Button btn00, btn01, btn02,
            btn10, btn11, btn12,
            btn20, btn21, btn22,
            btnRestart;

    @FXML
    private Label lblPlayer, lblPlayerScore, lblTieScore,
            lblRobotScore,
            lblCurrentStreak, lblLongestStreak, lblTurn,
            lblTimer;

    @FXML
    private ChoiceBox<String> cbDifficulties;

    private Button[][] btnArray = new Button[3][3];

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

        initializeNewGame();

        cbDifficulties.getItems().addAll("Easy", "Medium", "Hard");
        cbDifficulties.setValue("Easy");

        cbDifficulties.valueProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                restartGame(null);
            }

        });

    }

    @Override
    public void initData(Client client, Player player, Session session, SceneManager sceneManager) {
        this.client = client;
        this.player = player;
        this.session = session;
        this.sceneManager = sceneManager;

        lblPlayer.setText(player.getName() + " (X)");
        lblPlayerScore.setText("0");
    }

    public void switchToMenu(MouseEvent event) throws IOException {

        sceneManager.switchTo("/layouts/menu.fxml", "/styles/menu.css", 600, 350);
    }
    // I have to call this method instead of the setter, to ensure loading before
    // initialize
    // Therefore Player could be null that way

    public void initializeNewGame() {

        System.out.println("Initializing new game...");

        game = new Game(this.btnArray);

        if (game.start() == 0) {
            GamePlayer gamePlayer1 = new GamePlayer(this.player, "X", null, true);

            MoveStrategy easyMove = new EasyMove();
            this.moveStrategy = easyMove;

            GamePlayer gamePlayer2 = new GamePlayer(null, "O", easyMove, false);

            game.setGamePlayer(gamePlayer1, gamePlayer2);
            game.currentPlayer = gamePlayer1;
            lblTurn.setText("It's X's turn");

        } else {
            GamePlayer gamePlayer1 = new GamePlayer(this.player, "X", null, false);

            MoveStrategy easyMove = new EasyMove();
            this.moveStrategy = easyMove;

            GamePlayer gamePlayer2 = new GamePlayer(null, "O", easyMove, true);

            game.setGamePlayer(gamePlayer1, gamePlayer2);

            game.currentPlayer = gamePlayer2;
            lblTurn.setText("It's O's turn");

            disableButtons();

            sleep(() -> {

                enableButtons();

            }, easyMove);

        }
        timer();
    }

    public void sleep(Runnable afterDelay, MoveStrategy moveStrategy) {

        System.out.println("Simulating UI freeze with new thread... Starting new thread...");

        new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {

                e.printStackTrace();

            }

            Platform.runLater(() -> {
                afterDelay.run();
                moveStrategy.makeMove(btnArray);
            });

        }).start();

    }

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

    public void stopTimer() {
        stopTimer = true;
        if (countdownThread != null) {
            countdownThread.interrupt();
        }
    }

    public void update(ActionEvent event) {

        GamePlayer gamePlayer = game.currentPlayer;
        String currentSymbol = game.currentPlayer.getSymbol();

        if (event != null) {
            Button btn = (Button) event.getSource();

            if (!btn.getText().isEmpty()) {
                System.out.println("There is already a symbol set");
                return;
            }

            btn.setText(currentSymbol);
        }
        game.updateGame();
        checkGameStatus(currentSymbol);

        stopTimer();

        if (game.isWin == true || game.isTie == true) {
            System.out.println("Game won or tie!");
            System.out.println(game.isTie);
            System.out.println(game.isWin);
            return;
        }

        timer();
        lblTurn.setText("It's " + game.currentPlayer.getSymbol() + "'s turn");

        if (gamePlayer.getMoveStrategy() == null) {
            disableButtons();
            sleep(() -> {

                enableButtons();

            }, this.moveStrategy);
        }

    }

    public void disableButtons() {
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setDisable(true);
            }
        }
    }

    public void enableButtons() {
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setDisable(false);
            }
        }
    }

    public void restartGame(ActionEvent event) {

        enableButtons();

        if (game.isWin == true || game.isTie == true) {
            System.out.println("Current game status is either a win by X or O e.g. a Tie!");
            for (int i = 0; i < btnArray.length; i++) {
                for (int j = 0; j < btnArray[i].length; j++) {
                    btnArray[i][j].setText("");
                }
            }

            session.addGame(game);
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
     * - Adds the completed game to the session.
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

            session.addGame(game);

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
     * In all cases:
     * - The finished game is added to the session history.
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

        session.addGame(game);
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

    public void setScore(Label lblScore) {

        String score = lblScore.getText();
        String cleanScore = makeCleanScore(score);
        int scoreInt = Integer.parseInt(cleanScore);
        scoreInt++;
        lblScore.setText(Integer.toString(scoreInt));

    }

    public String makeCleanScore(String score) {
        return score.replaceAll("[^0-9]", "");
    }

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
