package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.Player;

import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.scenemanager.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

/**
 * Controller class for the main menu view.
 * 
 * This class manages the navigation between different game modes and
 * acts as the entry point after a successful login or registration.
 * 
 * It receives user and session data through the {@code initData(...)} method
 * to maintain context between scene switches.
 */
public class Menu implements Initializable, InitializableWithData {

    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    @FXML
    Button btnMode1, btnMode2;

    @FXML
    Label lblInfo1, lblInfo2, lblInfo3, lblInfo4;

    /**
     * Initializes the controller when {@code menu.fxml} is loaded.
     * Sets up tooltips to provide users with helpful descriptions
     * of the different game modes available in the menu.
     * 
     * The tooltips explain:
     * <ul>
     * <li>Playing against the computer (bot opponent)</li>
     * <li>Playing together on one device (local multiplayer)</li>
     * </ul>
     *
     * @param location  the location used to resolve relative paths for the root
     *                  object, or {@code null} if unknown
     * @param resources the resources used to localize the root object, or
     *                  {@code null} if not localized
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        Tooltip tooltip = new Tooltip("Play against the computer! The bot will try to beat you in Tic Tac Toe.");

        Tooltip.install(lblInfo1, tooltip);
        tooltip.setShowDelay(Duration.millis(100));

        Tooltip tooltip2 = new Tooltip("Play together on one device - like with a friend or your brother.");

        Tooltip.install(lblInfo2, tooltip2);

        tooltip2.setShowDelay(Duration.millis(100));

        Tooltip tooltip3 = new Tooltip("View the Leaderboard to see which place you belong to!");

        Tooltip.install(lblInfo3, tooltip3);
        tooltip3.setShowDelay(Duration.millis(100));

        Tooltip tooltip4 = new Tooltip("Play against a second javaFX window locally!");

        Tooltip.install(lblInfo4, tooltip4);
        tooltip4.setShowDelay(Duration.millis(100));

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
    }

    /**
     * Handles the scene transition to Mode 1 view.
     * Typically triggered by an action event, such as clicking a button.
     * Delegates the scene change to the {@link SceneManager}, loading the
     * corresponding FXML and CSS resources with specified window size.
     * 
     * @param event the action event that triggered the transition
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToMode1(ActionEvent event) throws IOException {

        sceneManager.switchTo("/layouts/mode1.fxml", "/styles/mode1.css", 781, 920);
    }

    /**
     * Handles the scene transition to Mode 2 view.
     * Typically triggered by an action event, such as clicking a button.
     * Delegates the scene change to the {@link SceneManager}, loading the
     * corresponding FXML and CSS resources with specified window size.
     * 
     * @param event the action event that triggered the transition
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToMode2(ActionEvent event) throws IOException {
        sceneManager.switchTo("/layouts/mode2.fxml", "/styles/mode2.css", 781, 920);
    }

    public void switchToMode3(ActionEvent event) throws IOException {
        sceneManager.switchTo("/layouts/mode3.fxml", "/styles/mode3.css", 781, 920);
    }

    public void switchToLeaderboard(ActionEvent event) throws IOException {

        sceneManager.switchTo("/layouts/leaderboard.fxml", "/styles/leaderboard.css", 1457, 800);
    }

}
