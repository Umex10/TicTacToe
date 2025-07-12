package at.fhj.msd.game;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.controller.Menu;
import at.fhj.msd.controller.SignUp;
import at.fhj.msd.model.Player;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class Mode1 implements Initializable {

    private Client client;
    private Player player;
    private Session session;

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
            lblCurrentStreak, lblLongestStreak;

    @FXML
    private CheckBox cbDifficulties;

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

        game = new Game(this.btnArray);

    }

    public void switchToMenu(MouseEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/menu.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());
        Menu controllerMenu = loader.getController();
        controllerMenu.setClient(this.client);
        controllerMenu.setPlayer(player);
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/menu.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

    }

    // I have to call this method instead of the setter, to ensure loading before
    // initialize
    // Therefore Player could be null that way

    public void initData(Client client, Player player) {
        this.client = client;
        this.player = player;

        session = new Session();

        lblPlayer.setText(player.getName());
        lblPlayerScore.setText("0");
    }

    public void setBtn00(ActionEvent event) {

        if (!btn00.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn00.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn01(ActionEvent event) {

        if (!btn01.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn01.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn02(ActionEvent event) {

        if (!btn02.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn02.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn10(ActionEvent event) {

        if (!btn10.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn10.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn11(ActionEvent event) {

        if (!btn11.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn11.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn12(ActionEvent event) {

        if (!btn12.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn12.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn20(ActionEvent event) {

        if (!btn20.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn20.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn21(ActionEvent event) {

        if (!btn21.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn21.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

    }

    public void setBtn22(ActionEvent event) {

        if (!btn22.getText().isEmpty()) {
            System.out.println("There is already a symbol, not possible to set one here");
            return;
        }

        String currentSymbol = game.getCurrentSymbol();
        btn22.setText(currentSymbol);
        checkGameStatus(currentSymbol);
        game.setCurrentSymbol();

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

    /**
     * This method helps to restart in a clean way.
     * 
     * If there is a winner, or a tie, we will set all button contents to "", since
     * the game is finished.
     * --> We will include the finished game into session
     * If there is no winner, nor a tie, we will also set all button contents to "".
     * --> But in this case we will not include game in to session, just restart it!
     * 
     * @param event
     */

    public void restartGame(ActionEvent event) {

        enableButtons();

        if (game.getWinner().equals("X") || game.getWinner().equals("O") || game.checkTie()) {
            System.out.println("Current game status is either a win by X or O e.g. a Tie!");
            for (int i = 0; i < btnArray.length; i++) {
                for (int j = 0; j < btnArray[i].length; j++) {
                    btnArray[i][j].setText("");
                }
            }

            session.addGame(game);

            game = new Game(btnArray);
            return;
        }

        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                btnArray[i][j].setText("");
            }
        }

        game = new Game(btnArray);
        System.out.println("---------------------------------------------------------------");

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
        if (game.checkWin(currentSymbol)) {

            game.setWinner(currentSymbol);
            disableButtons();

            setScoreOnRightLabel(currentSymbol);

            session.addToStreak(currentSymbol);
            session.getStreak();

            updateStreaks(currentSymbol);

            return;

        }

        if (game.checkTie()) {
            game.setWinner("TIE");
            System.out.println("It's a Tie!");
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
