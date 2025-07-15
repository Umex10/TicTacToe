package at.fhj.msd.util;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.Session;
import at.fhj.msd.model.Player;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

    private final Stage stage;
    private final Scene scene;

    private final HashMap<String, Parent> sceneRoots = new HashMap<>();

    private Client client;
    private Player player;
    private Session session;

    public SceneManager(Stage stage, Scene initialScene, Client client) {
        this.stage = stage;
        this.scene = initialScene;
        this.client = client;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public void switchTo(String fxmlPath, String cssPath, double width, double height) {
        try {

            Parent root;
            if (!sceneRoots.containsKey(fxmlPath)) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                root = loader.load();

                Object controller = loader.getController();

                if (controller instanceof InitializableWithData) {
                    ((InitializableWithData) controller).initData(this.client, this.player, this.session, this);
                }

                sceneRoots.put(fxmlPath, root);
            } else {
                root = sceneRoots.get(fxmlPath);
            }

            scene.setRoot(root);
            scene.getStylesheets().clear();
            if (cssPath != null) {
                scene.getStylesheets().add(getClass().getResource(cssPath).toExternalForm());
            }

            stage.setWidth(width);
            stage.setHeight(height);
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}