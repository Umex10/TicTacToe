package at.fhj.msd.model;

import java.io.Serializable;

/**
 * Represents a player in the Tic Tac Toe application.
 * <p>
 * This class encapsulates the player's unique ID and name. It is used to identify
 * and manage players during the game and across sessions.
 * </p>
 * <p>
 * The {@code Player} class is serializable, allowing it to be transferred over the network
 * or persisted as part of the game state.
 */

public class Player implements Serializable {

    private String id;
    private String name;

    public Player(String id, String name) {

        this.id = id;
        this.name = name;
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
