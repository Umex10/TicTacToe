package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;

import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.Player;
import at.fhj.msd.model.SignUpObject;
import at.fhj.msd.util.HashKey;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.scenemanager.SceneManager;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.fxml.Initializable;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;

import javafx.scene.input.MouseEvent;

/**
 * Controller class for the Sign-Up view in the Tic Tac Toe application.
 * <p>
 * This class manages the user registration process, including input validation,
 * interaction with the server, and scene transitions. It handles user input for
 * name, email, password (key), and confirmation key, ensuring all fields meet
 * the required criteria before enabling the Sign-Up button.
 * </p>
 * <p>
 * Upon successful registration, the user is added to the system, and the scene
 * transitions to the main menu. If the registration fails (e.g., the email is
 * already in use), an error message is displayed.
 * </p>
 * <p>
 * The {@code SignUp} class also integrates with the {@link SceneManager} to
 * handle scene transitions and with the {@link Client} to communicate with the
 * server for account creation.
 * </p>
 */
public class SignUp implements Initializable, InitializableWithData {

    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    TextField txtName, txtEmail, txtKey, txtConfirmKey;

    @FXML
    Button btnSignUp;

    @FXML
    Label lblNameError, lblEmailError, lblKeyError, lblKeyConfirmError;

    /**
     * Initializes the signup view when the relating FXML is loaded.
     * 
     * This method sets up multiple listeners on the input fields (name, email, key,
     * and confirm key)
     * to validate user input in real-time. The validation ensures:
     * - The name and email fields meet the required format.
     * - The key (password) meets specified criteria.
     * - The confirm key matches the key.
     * 
     * If any validation fails or the keys do not match, the Sign-Up button is
     * disabled to prevent
     * invalid submissions. The {@link #checkFields()} method is used to verify all
     * fields collectively,
     * enabling the Sign-Up button only when all inputs are valid.
     * 
     * @param location  The location used to resolve relative paths for the root
     *                  object, or null if unknown.
     * @param resources The resources used to localize the root object, or null if
     *                  not localized.
     */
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

    /**
     * {@inheritDoc}
     */
    @Override
    public void initData(Client client, Player player, Session session, SceneManager sceneManager) {
        this.client = client;
        this.player = player;
        this.session = session;
        this.sceneManager = sceneManager;
    }

    /**
     * Handles the scene transition back to the Login view.
     * Typically triggered when the user clicks a "Login" label or button.
     * Delegates the scene change to the {@link SceneManager}, loading the
     * corresponding FXML and CSS resources.
     * 
     * @param event the mouse event that triggered the transition (e.g., mouse
     *              click)
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToLogin(MouseEvent event) throws IOException {
        sceneManager.switchTo("/layouts/login.fxml", "/styles/login.css", 400, 400);
    }

    /**
     * Switches the current scene to the main menu view.
     * Usually called after a successful sign-up or login.
     * The {@link SceneManager} handles the transition and layout setup.
     * 
     * Note that a session object is created, since it is necessary for the
     * Menucontroller.
     * Therefore we can finally set the Session as member of sceneManager to!
     * 
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToMenu() throws IOException {
        sceneManager.switchTo("/layouts/menu.fxml", "/styles/menu.css", 600, 450);
    }

    /**
     * Triggered when the sign-up button is clicked.
     * Collects the user input: name, email, key, and confirmation key.
     * Both keys are hashed for secure transmission.
     * 
     * Sends a {@code SignUpObject} containing the data to the server.
     * The server checks if the account already exists in its data.
     * 
     * Depending on the server reply:
     * - If the account exists, shows an error alert informing the user.
     * - If the account creation succeeds, shows a success alert,
     * stores the returned {@code Player} object in the {@code SceneManager},
     * and switches to the main menu.
     * 
     * @param event the action event triggered by clicking the sign-up button
     * @throws Exception if an error occurs during the sign-up process
     */
    public void sendDetails(ActionEvent event) throws Exception {

        String name = txtName.getText();
        String email = txtEmail.getText();
        String key = txtKey.getText();
        String confirmKey = txtConfirmKey.getText();

        String hashKey = HashKey.hashOfKey(key);
        String hashConfirmkey = HashKey.hashOfKey(confirmKey);

        SignUpObject signUpObject = new SignUpObject(name, email, hashKey, hashConfirmkey);

        client.ask(signUpObject);
        boolean status = (Boolean) client.read();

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
            player = (Player) client.read();
            sceneManager.setPlayer(player);
            switchToMenu();
        }

    }

    /**
     * Returns a string representation of this object,
     * indicating the associated client host information.
     *
     * @return a formatted string displaying the client's details
     */
    @Override
    public String toString() {
        return String.format("On host: %s", this.client.toString());
    }

    /**
     * Validates the given name according to specific rules.
     * 
     * Checks if the name length is between 2 and 30 characters and
     * if it only contains valid characters including letters (with
     * support for German umlauts, accented letters, and some special characters).
     * 
     * If invalid, an error message is displayed in red on the associated label.
     * If valid, a success message is shown in green.
     * 
     * @param name the name string to validate
     * @return {@code true} if the name meets all validation criteria, {@code false}
     *         otherwise
     */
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

    /**
     * Validates the given email address based on common email format rules.
     * 
     * Checks performed include:
     * - No whitespace allowed in the email.
     * - Exactly one '@' symbol must be present and not at the start.
     * - The domain part (after '@') must contain at least one '.' character.
     * - The top-level domain (after the last '.') must be at least 2 characters
     * long.
     * 
     * If any check fails, an error message is displayed in red on the associated
     * label.
     * If the email is valid, a success message is shown in green.
     * 
     * @param email the email string to validate
     * @return {@code true} if the email meets all validation criteria,
     *         {@code false} otherwise
     */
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

    /**
     * Validates the given key (password) based on length and character
     * requirements.
     * 
     * Validation criteria:
     * - Must not be empty.
     * - Must be at least 6 characters long.
     * - Must contain at least one uppercase letter.
     * - Must contain at least one lowercase letter.
     * - Must contain at least one digit.
     * - Must contain at least one special character (non-alphanumeric).
     * 
     * If any condition is not met, an error message is shown in red on the
     * associated label.
     * If the key is valid, a success message is displayed in green.
     * 
     * @param key the password string to validate
     * @return {@code true} if the key meets all criteria, {@code false} otherwise
     */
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

    /**
     * Validates that the confirmation key matches the original key.
     * 
     * Displays an error message in red if the keys do not match.
     * Displays a success message in green if they do.
     * 
     * @param key        the original password string
     * @param confirmKey the confirmation password string
     * @return {@code true} if confirmKey equals key, {@code false} otherwise
     */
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

    /**
     * Checks the validity of all input fields: name, email, key, and confirm key.
     * 
     * Calls the respective validation methods for each field and enables the
     * sign-up button only if all validations pass.
     * If any validation fails, the sign-up button is disabled to prevent
     * submission.
     */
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
