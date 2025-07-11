package at.fhj.msd.model;

import java.io.Serializable;

public class Player implements Serializable {

    private String id;
    private String name;
    private int wins;
    private int looses;

    public Player(String id, String name) {

        this.id = id;
        this.name = name;
        this.wins = 0;
        this.looses = 0;
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return String.format("ID: %s; name: %s", this.id, this.name);
    }

}
