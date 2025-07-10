package at.fhj.msd.model;

import java.io.Serializable;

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
