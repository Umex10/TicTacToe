package at.fhj.msd.controller;

import java.io.IOException;
import java.net.URL;

import java.util.ResourceBundle;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.engine.Session;
import at.fhj.msd.model.LoginObject;
import at.fhj.msd.model.Player;
import at.fhj.msd.util.HashKey;
import at.fhj.msd.util.InitializableWithData;
import at.fhj.msd.util.scenemanager.SceneManager;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javafx.scene.input.MouseEvent;

/**
 * Controller class for the Login view in the Tic Tac Toe application.
 * <p>
 * This class manages the user login process, including input validation,
 * interaction with the server, and scene transitions. It handles user input for
 * email and password (key), ensuring all fields meet the required criteria before
 * enabling the Login button.
 * </p>
 * <p>
 * Upon successful login, the user is authenticated, and the scene transitions to
 * the main menu. If the login fails (e.g., incorrect credentials), an error message
 * is displayed.
 * </p>
 * <p>
 * The {@code Login} class also integrates with the {@link SceneManager} to handle
 * scene transitions and with the {@link Client} to communicate with the server for
 * authentication.
 * </p>
 */
public class Login implements Initializable, InitializableWithData {

    private Client client;
    private Player player;
    private Session session;
    private SceneManager sceneManager;

    private Image dontShow;
    private Image show;

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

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

    /**
     * This method is automatically invoked when the {@code login.fxml} file is
     * loaded.
     * <p>
     * It initializes the login screen's interactive behavior, focusing on usability
     * and form validation.
     * Initially, the sign-in button is disabled to prevent submitting incomplete or
     * invalid input.
     * </p>
     * 
     * <p>
     * <strong>Key Behaviors:</strong>
     * </p>
     * <ul>
     * <li>Disables the sign-in button until all required input fields are
     * valid</li>
     * <li>Adds listeners to the email, key, and password fields to monitor changes
     * and validate input in real time</li>
     * <li>Ensures synchronization between the visible key field ({@code txtKey})
     * and the masked password field ({@code pwdKey}),
     * depending on whether the password visibility toggle ("eye" icon) is
     * active</li>
     * <li>Loads and sets the default image for the eye icon that toggles password
     * visibility</li>
     * </ul>
     *
     * <p>
     * This setup ensures a smooth and secure user experience, with immediate
     * feedback and consistent field synchronization.
     * </p>
     * 
     *
     * @param location  The location used to resolve relative paths for the root
     *                  object, or {@code null} if unknown
     * @param resources The resources used to localize the root object, or
     *                  {@code null} if not localized
     */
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
     * Handles the scene transition to the Sign-Up view.
     * This method is typically triggered when the user clicks the "Sign Up" label.
     * It delegates the scene change to the {@link SceneManager}, loading the
     * relating FXML and CSS.
     *
     * @param event the mouse event that triggered the transition (e.g., mouse
     *              click)
     * @throws IOException if the FXML or CSS resource could not be loaded
     */
    public void switchToSignUp(MouseEvent event) throws IOException {
        sceneManager.switchTo("/layouts/signUp.fxml", "/styles/signUp.css", 400, 600);

    }

    /**
     * Switches the current scene to the main menu view.
     * This is usually called after a successful login or registration.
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
     * This method is triggered when the login button is clicked.
     * It retrieves the current email and key entered by the user.
     * The key is hashed to generate a unique and consistent hash value.
     * 
     * A {@code LoginObject} containing the email and hash is sent to the server.
     * The server then checks the {@code data.json} file to verify if the
     * credentials exist.
     * 
     * The client waits for the server's response to determine whether the login
     * was successful or not. The result is then shown in an alert dialog.
     * 
     * On successful login:
     * - A {@code Player} object is created and returned by the server.
     * - This object has a unique and persistent ID across logins.
     * - The {@code Player} is stored in the {@code SceneManager} for later use.
     * 
     * @param event the action event triggered by clicking the login button
     * @throws Exception if an error occurs during the login process
     */
    public void sendDetails(ActionEvent event) throws Exception {

        String email = txtEmail.getText();
        String key = txtKey.getText();

        String hashKey = HashKey.hashOfKey(key);

        LoginObject loginObject = new LoginObject(email, hashKey);

        client.ask(loginObject);
        boolean status = (Boolean) client.read();

        if (status) {
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Login successful!");
            alert.setHeaderText("Welcome back!");
            alert.setContentText("You have successfully logged in.\nLet's play Tic Tac Toe!");
            alert.getDialogPane().getStylesheets()
                    .add(getClass().getResource("/styles/alert-style.css").toExternalForm());
            alert.showAndWait();

            player = (Player) client.read();
            sceneManager.setPlayer(player);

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

    /**
     * This method is triggered whenever the user changes the content of the email,
     * key, or password text fields. It checks if the inputs meet the required
     * criteria
     * to enable the submission button.
     * <p>
     * The purpose is to ensure that only valid or at least non-empty data can be
     * sent to the server,
     * reducing the chance of sending invalid or incomplete information.
     * <p>
     * Returns {@code true} if both the email and key/password fields are not empty,
     * allowing the button to be activated; otherwise, returns {@code false}.
     *
     * @return {@code true} if input fields are filled, {@code false} otherwise
     */
    public boolean checkFields() {

        String email = txtEmail.getText();
        // String key = txtKey.getText();
        String key = pwdKey.getText();

        if (!email.isEmpty() && !key.isEmpty()) {
            return true;
        }

        return false;

    }

    /**
     * Toggles the visibility of the key (password) field when the eye icon is
     * clicked.
     * <p>
     * If the eye icon currently indicates "hidden" (don't show), clicking it will
     * switch to "show" mode, revealing the key in a regular text field.
     * If it currently shows the key, clicking will hide it again by switching
     * back to the password field.
     * <p>
     * The method also updates the eye icon image accordingly and manages the
     * focus and caret position to provide a smooth user experience.
     * 
     * @param event the mouse event triggered by clicking the eye icon
     */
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
