package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;
import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class SignUp implements Initializable {

    private Client client;
    private Player player;

    public void setClient(Client client) {
        this.client = client;
    }

    private Parent root;
    private Stage stage;
    private Scene scene;

    @FXML
    TextField txtName, txtEmail, txtKey, txtConfirmKey;

    @FXML
    Button btnSignUp;

    @FXML
    Label lblNameError, lblEmailError, lblKeyError, lblKeyConfirmError;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        txtName.textProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                String name = txtName.getText();
                validName(name);
            }

        });

        txtEmail.textProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                String email = txtEmail.getText();
                validEmail(email);
            }

        });

        txtKey.textProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                String key = txtKey.getText();
                if (!validKey(key)) {
                    txtConfirmKey.setDisable(true);
                } else {
                    txtConfirmKey.setDisable(false);
                }
            }

        });

        if (!validKey(txtKey.getText())) {
            txtConfirmKey.setDisable(true);
        }

        txtConfirmKey.textProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {

                String confirmKey = txtConfirmKey.getText();
                String key = txtKey.getText();
                validConfirmKey(confirmKey, key);

            }

        });

        // ? Code section For Button. Should be "enables", when every field is valid

        btnSignUp.setDisable(true);
        btnSignUp.setDefaultButton(true);

        ChangeListener<String> listener = (obs, oldVal, newVal) -> {
            checkFields();
        };

        txtName.textProperty().addListener(listener);
        txtEmail.textProperty().addListener(listener);
        txtKey.textProperty().addListener(listener);
        txtConfirmKey.textProperty().addListener(listener);

    }

    public void switchToLogin(MouseEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/layouts/login.fxml"));
        root = loader.load();
        Platform.runLater(() -> root.requestFocus());

        Login controllerLogin = loader.getController();
        controllerLogin.setClient(this.client);

        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/login.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    public void switchToMenu() throws IOException {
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

        String name = txtName.getText();
        String email = txtEmail.getText();
        String key = txtKey.getText();
        String confirmKey = txtConfirmKey.getText();

        String hashKey = hashOfKey(key);
        String hashConfirmkey = hashOfKey(confirmKey);

        SignUpObject signUpObject = new SignUpObject(name, email, hashKey, hashConfirmkey);

        client.ask(signUpObject);
        boolean status = client.getStatus();

        if (status) {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Account already exists!");
            alert.setHeaderText("Sign Up failed");
            alert.setContentText("An account with this email address already exists.\n" + //
                    "Please log in or use a different email.");
            alert.getDialogPane().getStylesheets()
                    .add(getClass().getResource("/styles/alert-style.css").toExternalForm());
            alert.showAndWait();

        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Account Created");
            alert.setHeaderText("Sign Up successful");
            alert.setContentText("Your account has been created successfully.\n" +
                    "Welcome to my service!");
            alert.getDialogPane().getStylesheets()
                    .add(getClass().getResource("/styles/alert-style.css").toExternalForm());
            alert.showAndWait();
            player = client.getPlayer();
            switchToMenu();
        }

    }

    @Override
    public String toString() {
        return String.format("On host: %s", this.client.toString());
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

    public boolean validName(String name) {
        lblNameError.setStyle("-fx-text-fill: red");

        boolean status = true;

        if (name.length() < 2 || name.length() > 30) {
            lblNameError.setText("Name has to be at least of length 2");
            status = false;
        }

        if (!name.matches("[A-Za-zÄÖÜäöüßéèêëÉÈÊËçÇñÑ'\\- ]+")) {
            status = false;
        }

        if (status) {
            lblNameError.setText("Name is valid!");
            lblNameError.setStyle("-fx-text-fill: green");
        }

        return status;
    }

    public boolean validEmail(String email) {
        lblEmailError.setStyle("-fx-text-fill: red"); // it's not staying green the whole time

        boolean status = true;

        if (email.contains(" ")) {
            lblEmailError.setText("The email can't contain white spaces");
            status = false;
        }

        int atPs = email.indexOf("@");
        int lastAtPs = email.lastIndexOf("@");

        if (atPs <= 0 || atPs != lastAtPs) {
            lblEmailError.setText("There is something wrong with the @ symbol");
            status = false;
        }

        String domain = email.substring(atPs + 1);
        if (!domain.contains(".")) {
            lblEmailError.setText("There is no '.' in the domain!");
            status = false;
        }

        String topLevel = domain.substring(domain.lastIndexOf(".") + 1);
        if (topLevel.length() < 2) {
            lblEmailError.setText("Check topLevelDomain!");
            status = false;
        }

        if (status) {
            lblEmailError.setText("Email is valid!");
            lblEmailError.setStyle("-fx-text-fill: green");
        }

        return status;
    }

    public boolean validKey(String key) {

        // If not set, it will set the error message directly on the start of the app
        if (key.equals("")) {
            return false;
        }

        lblKeyError.setStyle("-fx-text-fill: red");

        boolean status = true;

        if (key.length() < 6) {
            status = false;
        }
        boolean hasUpper = key.matches(".*[A-Z].*");
        boolean hasLower = key.matches(".*[a-z].*");
        boolean hasDigit = key.matches(".*[0-9].*");
        boolean hasSpecial = key.matches(".*[^a-zA-Z0-9].*");

        if (!(hasUpper && hasLower && hasDigit && hasSpecial)) {
            lblKeyError.setText("Check for: upper, lower, digit and special");
            status = false;
        }

        if (status) {
            lblKeyError.setText("Key is valid!");
            lblKeyError.setStyle("-fx-text-fill: green");
        }

        return status;
    }

    public boolean validConfirmKey(String key, String confirmKey) {
        lblKeyConfirmError.setStyle("-fx-text-fill: red");

        boolean status = true;

        if (!confirmKey.equals(key)) {
            lblKeyConfirmError.setText("Confirm Key is not the same as Key!");
            status = false;
        }

        if (status) {
            lblKeyConfirmError.setText("Confirm Key is valid!");
            lblKeyConfirmError.setStyle("-fx-text-fill: green");
        }

        return status;

    }

    public void checkFields() {
        String name = txtName.getText();
        String email = txtEmail.getText();
        String key = txtKey.getText();
        String confirmKey = txtConfirmKey.getText();

        if (validName(name) && validEmail(email) && validKey(key) && validConfirmKey(key, confirmKey)) {
            btnSignUp.setDisable(false);
        } else {
            btnSignUp.setDisable(true);
        }
    }

}
