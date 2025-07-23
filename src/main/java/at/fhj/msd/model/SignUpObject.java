package at.fhj.msd.model;

import java.io.Serializable;

/**
 * Represents the data object used for user registration in the Tic Tac Toe
 * application.
 * <p>
 * This class encapsulates the user's registration details, including name,
 * email,
 * registration key, confirmation key, and a unique ID.
 * It is used to transfer registration data between the client and server when a
 * user
 * successfully registers.
 * </p>
 * <p>
 * The {@code SignUpObject} is serializable, allowing it to be sent over the
 * network
 * as part of the registration process.
 *
 */
public class SignUpObject implements Serializable {

    // private HashMap<String, String> map;
    private String name;
    private String email;
    private String key;
    private String confirmKey;
    private String id;

    public SignUpObject(String name, String email, String key, String confirmKey) {

        this.name = name;
        this.email = email;
        this.key = key;
        this.confirmKey = confirmKey;
        this.id = "";

    }

    public String getName() {
        return this.name;
    }

    public String getEmail() {
        return this.email;
    }

    public String getKey() {
        return this.key;
    }

    public String getConfirmKey() {
        return this.confirmKey;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (!(other instanceof SignUpObject))
            return false;
        SignUpObject signUpObject = (SignUpObject) other;
        return this.email.equals(signUpObject.getEmail());
    }
}
