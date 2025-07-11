package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.Mode1;
import at.fhj.msd.game.Mode2;
import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;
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
import javafx.stage.Stage;
import javafx.util.Duration;

public class Menu implements Initializable {

    private Client client;
    private Player player;

    public void setClient(Client client) {
        this.client = client;
    }

    public void setPlayer(Player player) {
        this.player = player;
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

    public void switchToMode1(ActionEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/mode1.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());
        Mode1 controllerMode1 = loader.getController();
       // controllerMode1.setClient(this.client);
       // controllerMode1.setPlayer(this.player);
        controllerMode1.initData(client, player);
        
        
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/mode1.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

    }

    public void switchToMode2(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/mode2.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());
        Mode2 controllerMode2 = loader.getController();
        controllerMode2.setClient(this.client);
        controllerMode2.setPlayer(this.player);
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/mode2.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

}
