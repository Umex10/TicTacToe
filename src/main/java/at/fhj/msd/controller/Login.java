package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import at.fhj.msd.LoginObject;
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
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class Login implements Initializable {

    private Client client;

    public void setClient(Client client) {
        this.client = client;
    }

    private AnchorPane anchor;
    private Parent root;
    private Stage stage;
    private Scene scene;

    @FXML
    TextField txtEmail, txtKey;

    @FXML
    Button btnEye, btnSignIn;

    @FXML
    Label lblForgotKey, lblSignUp;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

    public void switchToSignUp(MouseEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/signUp.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());

        SignUp controllerSignUp = loader.getController();
        controllerSignUp.setClient(this.client);
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

    }

     public void sendDetails(ActionEvent event) throws Exception {

        String email = txtEmail.getText();
        String key = txtKey.getText();
       

        if (email.isEmpty() || key.isEmpty()) {
            return;
        }

        LoginObject loginObject = new LoginObject(email, key);

        client.ask(loginObject);

    }

}
