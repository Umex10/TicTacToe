package at.fhj.msd.game;

import java.io.Serializable;

public class Move implements Serializable {

    public int r;
    public int c;

    public Move(int r, int c) {
        this.r = r;
        this.c = c;
    }

    @Override
    public String toString() {
        return String.format("MOVE ---- row: %d; col: %d", this.r, this.c);
    }

}
