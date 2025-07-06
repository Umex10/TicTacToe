package at.fhj.msd;

import java.io.Serializable;

public class LoginObject implements Serializable {

    private String email;
    private String key;

    public LoginObject(String email, String key) {

        
        this.email = email;
        this.key = key;
    

    }

}
