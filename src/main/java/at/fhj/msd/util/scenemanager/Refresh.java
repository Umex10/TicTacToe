package at.fhj.msd.util.scenemanager;

/**
 * Functional interface for refreshing or reinitializing the game state.
 * <p>
 * Classes implementing this interface should provide logic to reset and start a
 * new game round,
 * typically by reinitializing all relevant UI elements and game data.
 */
@FunctionalInterface
public interface Refresh {

    /**
     * Triggers the initialization of a new game round.
     * Implementations should reset the game state and UI for a fresh start.
     */
    public void callInitializeNewGame();

}
