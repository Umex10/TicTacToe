package at.fhj.msd.game.dto;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class StreamInfo implements Serializable {

    public String playerID;
    public ObjectOutputStream oos;
    public ObjectInputStream ois;

    public StreamInfo(String playerID, ObjectOutputStream oos, ObjectInputStream ois) {
        this.playerID = playerID;
        this.oos = oos;
        this.ois = ois;

    }

}
