package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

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


        root = FXMLLoader.load(getClass().getResource("/layouts/signUp.fxml"));
        Platform.runLater(() -> root.requestFocus());
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

    }

    public void switchToLogin(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("/layouts/login.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

}
