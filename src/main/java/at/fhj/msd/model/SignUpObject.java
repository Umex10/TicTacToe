package at.fhj.msd.model;

import java.io.Serializable;
import java.util.HashMap;

public class SignUpObject implements Serializable {

    //private HashMap<String, String> map;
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
        /*this.map = new HashMap<>();
        map.put(email, key);*/

    }

    /*public HashMap<String, String> getMap() {
        return this.map;
    }*/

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
        if (this == other) return true;
        if (!(other instanceof SignUpObject)) return false;
        SignUpObject signUpObject = (SignUpObject) other;
        return this.email.equals(signUpObject.getEmail());
    }
}
