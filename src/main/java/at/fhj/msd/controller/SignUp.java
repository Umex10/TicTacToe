package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import at.fhj.msd.SignUpObject;
import at.fhj.msd.client.Client;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class SignUp implements Initializable {

    private Client client;

    public void setClient(Client client) {
        this.client = client;
    }

    private Parent root;
    private Stage stage;
    private Scene scene;

    @FXML
    TextField txtName, txtEmail, txtKey, txtConfirmKey;

    @FXML
    Button btnEye, btnSignUp;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

    public void switchToLogin(MouseEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/login.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());

        Login controllerLogin = loader.getController();
        controllerLogin.setClient(this.client);

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    public void sendDetails(ActionEvent event) throws Exception {

        String name = txtName.getText();
        String email = txtEmail.getText();
        String key = txtKey.getText();
        String confirmKey = txtConfirmKey.getText();

        if (name.isEmpty() || email.isEmpty() || key.isEmpty() || confirmKey.isEmpty()) {
            return;
        }

        SignUpObject signUpObject = new SignUpObject(name, email, key, confirmKey);

        client.ask(signUpObject);

    }

    @Override
    public String toString() {
        return String.format("On host: %s", this.client.toString());
    }

}
