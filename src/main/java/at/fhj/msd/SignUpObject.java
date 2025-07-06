package at.fhj.msd;

import java.io.Serializable;

public class SignUpObject implements Serializable{

    private String name;
    private String email;
    private String key;
    private String confirmKey;

    public SignUpObject(String name, String email, String key, String confirmKey) {

        this.name = name;
        this.email = email;
        this.key = key;
        this.confirmKey = confirmKey;

    }
}
