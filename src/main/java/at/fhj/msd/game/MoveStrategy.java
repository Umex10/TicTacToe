package at.fhj.msd.game;

@FunctionalInterface
public interface MoveStrategy {

    public Move makeMove(String[][] btnArray);

}
