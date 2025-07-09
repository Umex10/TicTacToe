package at.fhj.msd;

import java.io.IOException;

import at.fhj.msd.client.Client;
import at.fhj.msd.controller.Login;
import at.fhj.msd.controller.SignUp;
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

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/login.fxml"));

        Parent root = loader.load();

        Login controllerLogin = loader.getController();

        new Thread(() -> {
            try {
                Client client = new Client("127.0.0.1", 1234);
                Platform.runLater(() -> {

                    controllerLogin.setClient(client);

                });

            } catch (IOException e) {
                System.out.println("Error while creating new Thread for Client initialization");
                e.printStackTrace();
            }
        }).start();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/login.css").toExternalForm());
        stage.setTitle("TicTacToe");
        stage.setScene(scene);
        stage.show();
    }
}
