package at.fhj.msd.model;

import java.io.Serializable;

/**
 * Represents the data object used for user login in the Tic Tac Toe application.
 * <p>
 * This class encapsulates the user's login details, including email and password.
 * It is used to transfer login data between the client and server when a user
 * attempts to log in.
 * </p>
 * <p>
 * The {@code LoginObject} is serializable, allowing it to be sent over the network
 * as part of the login
 * </p>
 */
public class LoginObject implements Serializable {

    private String email;
    private String key;

    public LoginObject(String email, String key) {

        this.email = email;
        this.key = key;

    }

    public String getEmail() {
        return this.email;
    }

    public String getKey() {
        return this.key;
    }

}
