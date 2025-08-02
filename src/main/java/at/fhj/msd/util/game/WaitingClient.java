package at.fhj.msd.util.game;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

import at.fhj.msd.game.dto.GameDetails;

public class WaitingClient implements Serializable {
    public ObjectOutputStream oos;
    public ObjectInputStream ois;
    public GameDetails details;

    public WaitingClient(ObjectOutputStream oos, ObjectInputStream ois, GameDetails details) {
        this.oos = oos;
        this.ois = ois;
        this.details = details;
    }
}