package at.fhj.msd.game;

import java.io.IOException;

import at.fhj.msd.client.Client;
import at.fhj.msd.controller.Menu;
import at.fhj.msd.controller.SignUp;
import at.fhj.msd.model.Player;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class Mode1 {

    private Client client;
    private Player player;

    public void setClient(Client client) {
        this.client = client;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    private AnchorPane anchor;
    private Parent root;
    private Stage stage;
    private Scene scene;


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

}
