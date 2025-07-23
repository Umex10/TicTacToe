package at.fhj.msd.util.scenemanager;

import java.io.IOException;
import java.util.HashMap;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.InitializableWithData;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Manages switching between scenes in a JavaFX application.
 * <p>
 * The {@code SceneManager} is responsible for:
 * <ul>
 * <li>Loading FXML views and applying stylesheets</li>
 * <li>Passing shared data (e.g., client, player, session) to controllers</li>
 * <li>Caching loaded scenes for improved performance</li>
 * <li>Refreshing scenes if the controller implements {@link Refresh}</li>
 * </ul>
 * </p>
 * <p>
 * This class uses a {@link HashMap} to cache {@link SceneData} objects, which
 * store
 * both the root node and the controller for each FXML view. This allows
 * efficient
 * scene switching without reloading FXML files unnecessarily.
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
     * {@link SceneData} which holds the root node.
     */

    private final HashMap<String, SceneData> sceneRoots = new HashMap<>();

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
     * This method performs the following steps:
     * <ul>
     * <li>If the FXML view was not loaded before:
     * <ul>
     * <li>Loads the FXML file and caches its root and controller in a
     * {@link SceneData} object.</li>
     * <li>If the controller implements {@link InitializableWithData}, it is
     * initialized
     * with the current client, player, session, and this {@code SceneManager}
     * instance.</li>
     * </ul>
     * </li>
     * <li>If the FXML view was already loaded:
     * <ul>
     * <li>Retrieves the cached {@link SceneData} object.</li>
     * <li>If the controller implements {@link Refresh}, it calls
     * {@code callInitializeNewGame()}
     * to call a method. Due to the usage of SceneManager this is needed to ensure
     * that everything loads fine, since
     * the initialize method is only called once.</li>
     * </ul>
     * </li>
     * <li>Sets the root of the current scene to the loaded/cached root node.</li>
     * <li>Clears and applies the specified CSS stylesheet (if provided).</li>
     * <li>Adjusts the stage dimensions and centers it on the screen.</li>
     * </ul>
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
            Object controller;
            if (!sceneRoots.containsKey(fxmlPath)) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                root = loader.load();
                controller = loader.getController();
                SceneData sceneData = new SceneData(root, controller);
                if (controller instanceof InitializableWithData) {
                    ((InitializableWithData) controller).initData(this.client, this.player, this.session, this);
                }

                sceneRoots.put(fxmlPath, sceneData);
            } else {
                SceneData sceneData = sceneRoots.get(fxmlPath);
                root = sceneData.getRoot();
                controller = sceneData.getController();

                if (controller instanceof Refresh) {
                    Refresh refresh = (Refresh) controller;
                    refresh.callInitializeNewGame();
                }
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