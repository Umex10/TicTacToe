package at.fhj.msd.controller;

import java.io.IOException;
import java.io.Serializable;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.dto.LeaderboardManager;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.LeaderboardObject;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.scenemanager.Refresh;
import at.fhj.msd.util.scenemanager.SceneManager;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

/**
 * Controller class for the leaderboard view in the TicTacToe application.
 * <p>
 * Handles the initialization and population of the leaderboard table,
 * including binding leaderboard data to UI columns and displaying player
 * statistics.
 * Communicates with the server to fetch the latest leaderboard data and updates
 * the table accordingly.
 * Also manages scene transitions and supports refreshing the leaderboard view.
 * <p>
 * Implements {@link Initializable}, {@link InitializableWithData}, and
 * {@link Refresh}
 * for integration with the scene manager and game state logic.
 */
public class Leaderboard implements Initializable, InitializableWithData, Refresh, Serializable {

    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    private List<LeaderboardObject> leaderboardList = new ArrayList<>();
    private ObservableList<LeaderboardObject> observableLeaderboardList;

    @FXML
    ImageView imgView1, imgView2;

    @FXML
    TableView<LeaderboardObject> tblView;

    @FXML
    private TableColumn<LeaderboardObject, String> colPlace;
    @FXML
    private TableColumn<LeaderboardObject, String> colPlayerID;
    @FXML
    private TableColumn<LeaderboardObject, String> colName;
    @FXML
    private TableColumn<LeaderboardObject, Integer> colMatchesPlayed;
    @FXML
    private TableColumn<LeaderboardObject, Integer> colWins;
    @FXML
    private TableColumn<LeaderboardObject, Integer> colLosses;
    @FXML
    private TableColumn<LeaderboardObject, String> colWinrate;
    @FXML
    private TableColumn<LeaderboardObject, Integer> colTies;
    @FXML
    private TableColumn<LeaderboardObject, Integer> colCurrentStreak;
    @FXML
    private TableColumn<LeaderboardObject, Integer> colLongestStreak;

    /**
     * Initializes the leaderboard view and its UI components.
     * <p>
     * This method performs the following tasks:
     * <ul>
     * <li>Loads medal images from the resources folder and sets them in the
     * {@code ImageView} components.</li>
     * <li>Configures the {@code TableView} columns by binding them to the
     * corresponding properties
     * of the {@link LeaderboardObject} class using
     * {@link PropertyValueFactory}.</li>
     * <li>Prepares an empty {@link ObservableList} to hold the leaderboard data,
     * which will later
     * be populated and displayed in the table.</li>
     * </ul>
     * </p>
     * <p>
     * The {@code PropertyValueFactory} binds each column to a specific property in
     * the {@link LeaderboardObject}.
     * For example:
     * <ul>
     * <li>{@code colPlayerID} is bound to the {@code playerID} property.</li>
     * <li>{@code colWins} is bound to the {@code wins} property.</li>
     * <li>Other columns are similarly bound to their respective properties.</li>
     * </ul>
     * </p>
     * <p>
     * This setup ensures that when the {@link ObservableList} is updated, the table
     * view automatically
     * reflects the changes.
     * </p>
     *
     * @param location  the location used to resolve relative paths for the root
     *                  object, may be null
     * @param resources the resources used to localize the root object, may be null
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Image img = new Image(getClass().getResourceAsStream("/images/medal.png"));

        imgView1.setImage(img);
        imgView2.setImage(img);

        colPlace.setCellValueFactory(new PropertyValueFactory<>("place"));
        colPlayerID.setCellValueFactory(new PropertyValueFactory<>("playerID"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colMatchesPlayed.setCellValueFactory(new PropertyValueFactory<>("matchesPlayed"));
        colWins.setCellValueFactory(new PropertyValueFactory<>("wins"));
        colLosses.setCellValueFactory(new PropertyValueFactory<>("losses"));
        colWinrate.setCellValueFactory(new PropertyValueFactory<>("winrate"));
        colTies.setCellValueFactory(new PropertyValueFactory<>("ties"));
        colCurrentStreak.setCellValueFactory(new PropertyValueFactory<>("currentStreak"));
        colLongestStreak.setCellValueFactory(new PropertyValueFactory<>("longestStreak"));

        this.observableLeaderboardList = FXCollections.observableArrayList();

    }

    /**
     * {@inheritDoc}
     * calls fillTable();
     */
    @Override
    public void initData(Client client, Player player, Session session, SceneManager sceneManager) {
        this.client = client;
        this.player = player;
        this.session = session;
        this.sceneManager = sceneManager;

        fillTable();
    }

    /**
     * Requests the latest leaderboard data from the server and updates the table view.
     * <p>
     * This method performs the following steps:
     * <ul>
     *   <li>Sends a request to the server to retrieve the leaderboard data using the {@link Client} instance.</li>
     *   <li>Receives the server's response, which is expected to be a {@link List} of {@link LeaderboardObject} instances.</li>
     *   <li>Clears the local {@code leaderboardList} and repopulates it with the received data.</li>
     *   <li>Ensures type safety by checking if each object in the received list is an instance of {@link LeaderboardObject}.</li>
     *   <li>Updates the {@link ObservableList} with the new data, ensuring that the UI reflects the most recent statistics.</li>
     *   <li>Handles invalid server responses by printing an error message to the console.</li>
     * </ul>
     * </p>
     * <p>
     * The {@link ObservableList} is directly bound to the {@link TableView}, so any updates to the list
     * are automatically reflected in the UI.
     * </p>
     * <p>
     * Example of server response handling:
     * <ul>
     *   <li>If the response is a {@link List}, it is processed and added to the leaderboard.</li>
     *   <li>If the response is not a {@link List}, an error message is logged.</li>
     * </ul>
     * </p>
     */
    public void fillTable() {
        client.ask("Leaderboard");
        Object object = client.read();

        if (object instanceof List<?>) {
            List<?> rawList = (List<?>) object;
            leaderboardList.clear();

            for (Object o : rawList) {
                if (o instanceof LeaderboardObject) {
                    LeaderboardObject lbo = (LeaderboardObject) o;
                    leaderboardList.add(lbo);
                }
            }

            if (observableLeaderboardList == null) {
                observableLeaderboardList = FXCollections.observableArrayList();
            } else {
                observableLeaderboardList.clear();
            }

            observableLeaderboardList.addAll(leaderboardList);
            tblView.setItems(observableLeaderboardList);
        } else {
            System.out.println("Error while getting leaderboard list from server.");
        }
    }

    /**
     * Switches the scene to the main menu view.
     * <p>
     * Notifies the server before switching and uses the scene manager to load the
     * menu layout.
     * </p>
     *
     * @param event the mouse event that triggered the switch
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToMenu(MouseEvent event) throws IOException {
        client.ask("LEAVE_SCENE");
        sceneManager.switchTo("/layouts/menu.fxml", "/styles/menu.css", 600, 450);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void callInitializeNewGame() {

        fillTable();
    }

}
