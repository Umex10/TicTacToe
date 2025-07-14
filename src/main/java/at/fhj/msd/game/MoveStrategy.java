package at.fhj.msd.game;

import javafx.scene.control.Button;

@FunctionalInterface
public interface MoveStrategy {

    public void makeMove(Button[][] btnArray);

}
