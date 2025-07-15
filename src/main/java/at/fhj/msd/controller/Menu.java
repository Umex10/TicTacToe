package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.Mode1;
import at.fhj.msd.game.Mode2;
import at.fhj.msd.game.Session;
import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.SceneManager;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Menu implements Initializable, InitializableWithData {

    private Client client;
    private Player player;
    private Session session;
    private Parent menuRoot;
    private Parent moed1Root;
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

    public void setRoot(Parent root) {
        this.root = root;
        this.menuRoot = root;
    }

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    private Parent root;

    private Stage stage;
    private Scene scene;

    @FXML
    Button btnMode1, btnMode2;

    @FXML
    Label lblInfo1, lblInfo2;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        Tooltip tooltip = new Tooltip("Play against the computer! The bot will try to beat you in Tic Tac Toe.");

        Tooltip.install(lblInfo1, tooltip);
        tooltip.setShowDelay(Duration.millis(100));

        Tooltip tooltip2 = new Tooltip("Play together on one device - like with a friend or your brother.");

        Tooltip.install(lblInfo2, tooltip2);

        tooltip2.setShowDelay(Duration.millis(100));

    }

    @Override
    public void initData(Client client, Player player, Session session, SceneManager sceneManager) {
        this.client = client;
        this.player = player;
        this.session = session;
        this.sceneManager = sceneManager;
        session = new Session();
        this.sceneManager.setSession(session);
    }

    public void switchToMode1(ActionEvent event) throws IOException {

        sceneManager.switchTo("/layouts/mode1.fxml", "/styles/mode1.css", 781, 920);
    }

    public void switchToMode2(ActionEvent event) throws IOException {
        sceneManager.switchTo("/layouts/mode2.fxml", "/styles/mode2.css", 600, 295);
    }

}
