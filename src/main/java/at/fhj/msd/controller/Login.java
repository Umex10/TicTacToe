package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.model.LoginObject;
import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class Login implements Initializable {

    private Client client;
    private Player player;

    public void setClient(Client client) {
        this.client = client;
    }

    private AnchorPane anchor;
    private Parent root;
    private Stage stage;
    private Scene scene;

    private Image dontShow;
    private Image show;

    @FXML
    TextField txtEmail, txtKey;

    @FXML
    PasswordField pwdKey;

    @FXML
    Button btnSignIn;

    @FXML
    Label lblForgotKey, lblSignUp;

    @FXML
    ImageView imgEye;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        btnSignIn.setDisable(true);
        btnSignIn.setDefaultButton(true);

        ChangeListener<String> listener = new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                if (checkFields()) {
                    btnSignIn.setDisable(false);
                } else {
                    btnSignIn.setDisable(true);
                }
            }

        };

        txtEmail.textProperty().addListener(listener);
        txtKey.textProperty().addListener(listener);
        pwdKey.textProperty().addListener(listener);

        // ? Code section for Button eye

        pwdKey.textProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                txtKey.setText(pwdKey.getText());
            }

        });

        txtKey.textProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                pwdKey.setText(txtKey.getText());
            }

        });

        dontShow = new Image(getClass().getResourceAsStream("/images/DontShow.png"));
        show = new Image(getClass().getResourceAsStream("/images/Show.png"));

        imgEye.setImage(dontShow);

    }

    public void switchToSignUp(MouseEvent event) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/signUp.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());
        SignUp controllerSignUp = loader.getController();
        controllerSignUp.setClient(this.client);
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/signUp.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

    }

    public void switchToMenu() throws IOException {

        System.out.println("Halloooooooooooo");
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/menu.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());

        Menu controllerMenu = loader.getController();
        controllerMenu.setClient(this.client);
        controllerMenu.setPlayer(this.player);

        stage = (Stage) (txtEmail.getScene().getWindow());
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/menu.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

    }

    public void sendDetails(ActionEvent event) throws Exception {

        String email = txtEmail.getText();
        String key = txtKey.getText();

        String hashKey = hashOfKey(key);

        LoginObject loginObject = new LoginObject(email, hashKey);

        client.ask(loginObject);
        boolean status = client.getStatus();

        if (status) {
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Login successful!");
            alert.setHeaderText("Welcome back!");
            alert.setContentText("You have successfully logged in.\nLet's play Tic Tac Toe!");
            alert.getDialogPane().getStylesheets()
                    .add(getClass().getResource("/styles/alert-style.css").toExternalForm());
            alert.showAndWait();

            player = client.getPlayer();
            switchToMenu();

        } else {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Login failed");
            alert.setHeaderText("Account not found");
            alert.setContentText("We couldn't find an account with the provided email and password.\n" +
                    "Please check your credentials, try another account, or create a new one.");
            alert.getDialogPane().getStylesheets()
                    .add(getClass().getResource("/styles/alert-style.css").toExternalForm());
            alert.showAndWait();
        }

    }

    public String hashOfKey(String key) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] messageDigest = md.digest(key.getBytes());
            byte[] hashBytes = md.digest(messageDigest);

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            System.out.println("Error in setting hash algorithm");
            e.printStackTrace();
            return null;
        }

    }

    public boolean checkFields() {

        String email = txtEmail.getText();
        // String key = txtKey.getText();
        String key = pwdKey.getText();

        if (!email.isEmpty() && !key.isEmpty()) {
            return true;
        }

        return false;

    }

    public void changeEye(MouseEvent event) {
        Image current = imgEye.getImage();

        if (current == dontShow) {
            imgEye.setImage(show);
            txtKey.setVisible(true);
            txtKey.requestFocus();
            txtKey.deselect();
            txtKey.positionCaret(txtKey.getText().length());
            pwdKey.setVisible(false);

        } else {
            imgEye.setImage(dontShow);
            pwdKey.setVisible(true);
            pwdKey.requestFocus();
            pwdKey.deselect();
            pwdKey.positionCaret(txtKey.getText().length());
            txtKey.setVisible(false);

        }
    }

}
