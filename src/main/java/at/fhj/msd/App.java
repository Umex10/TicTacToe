package at.fhj.msd;

import java.io.IOException;

import at.fhj.msd.client.Client;
import at.fhj.msd.controller.Login;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.util.scenemanager.SceneManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @author Umejr Dzinovic
 */

public class App extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Initializes the JavaFX application by loading the Login view and setting up
     * the initial scene.
     * <p>
     * The {@code login.fxml} is loaded and shown as the first view. The
     * {@link Client} is initialized
     * in a separate thread to avoid blocking the JavaFX Application Thread and
     * ensure UI responsiveness.
     * </p>
     * <p>
     * Once the client is created, the {@link SceneManager} is also initialized. It
     * is responsible for
     * managing all future scene transitions by keeping a single {@link Stage}
     * instance and switching
     * only the root content of the scene.
     * </p>
     * <p>
     * Since the login screen is loaded manually (not through {@link SceneManager}),
     * its dependencies
     * such as the client, session and scene manager are injected afterwards via
     * setter
     * methods.
     * </p>
     * 
     * <p>
     * <strong>Key Responsibilities:</strong>
     * </p>
     * <ul>
     * <li>Load and display the login screen</li>
     * <li>Initialize the network client in a background thread</li>
     * <li>Ensure the UI remains responsive during client creation</li>
     * <li>Set up the {@link SceneManager} for centralized scene control</li>
     * </ul>
     *
     * @param stage the main stage for this application, provided by the JavaFX
     *              runtime
     * @throws Exception if the FXML loading fails
     */
    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/login.fxml"));

        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/login.css").toExternalForm());

        Login controllerLogin = loader.getController();

        new Thread(() -> {
            try {
                Client client = new Client("127.0.0.1", 1234);
                Platform.runLater(() -> {

                    SceneManager sceneManager = new SceneManager(stage, scene, client);
                    Session session = new Session();
                    sceneManager.setPlayer(null);
                    sceneManager.setSession(session);
                    controllerLogin.setClient(client);
                    controllerLogin.setSession(session);
                    controllerLogin.setSceneManager(sceneManager);

                });

            } catch (IOException e) {
                System.out.println("Error while creating new Thread for Client initialization");
                e.printStackTrace();
            }
        }).start();

        stage.setOnCloseRequest(event -> {
            System.out.println("JavaFX is closing...");

            controllerLogin.getClient().closeResources();

        });

        stage.setTitle("TicTacToe");
        stage.setScene(scene);
        stage.show();
    }
}
