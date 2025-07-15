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

/**
 * Manages switching between scenes in a JavaFX application.
 * <p>
 * The {@code SceneManager} is responsible for loading FXML views, applying
 * stylesheets,
 * passing shared data to controllers, and caching loaded scenes for
 * performance.
 * </p>
 */
public class SceneManager {

    private final Stage stage;
    private final Scene scene;

    /**
     * A cache storing already loaded FXML roots.
     * This avoids reloading FXML files unnecessarily and improves performance when
     * switching scenes.
     * The key is the FXML path, and the value is the corresponding loaded
     * {@link Parent} node.
     */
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

    /**
     * Switches the current scene to a new view defined by an FXML file.
     * <p>
     * If the FXML view was not loaded before, it will be loaded and cached.
     * If the associated controller implements {@link InitializableWithData}, it
     * will be initialized
     * with the current client, player, session, and this {@code SceneManager}
     * instance.
     * </p>
     *
     * @param fxmlPath the path to the FXML file defining the new view
     * @param cssPath  the path to a CSS file for styling the new view (can be
     *                 {@code null})
     * @param width    the desired width of the stage after switching
     * @param height   the desired height of the stage after switching
     */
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