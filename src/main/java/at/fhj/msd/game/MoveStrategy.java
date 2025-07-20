package at.fhj.msd.game;

import java.io.Serializable;

@FunctionalInterface
public interface MoveStrategy extends Serializable {

    public Move makeMove(String[][] btnArray);

}
