package at.fhj.msd.game.engine;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a session in the Tic Tac Toe game.
 * <p>
 * This class manages the games played during a session and tracks the streaks of symbols
 * (e.g., "X" or "O") for consecutive wins or plays. It provides functionality to add games,
 * manage streaks, and retrieve session-related data.
 * </p>
 * <p>
 * The {@code Session} class is serializable, allowing it to be persisted or transferred
 * over the network as part of the game state.
 * </p>
 */
public class Session implements Serializable {

    private List<Game> games;
    private List<String> streak;

    public Session() {
        this.games = new ArrayList<>();
        this.streak = new ArrayList<>();
    }

    public void addGame(Game game) {
        this.games.add(game);
    }

    public void addToStreak(String symbol) {
        this.streak.add(symbol);
    }

    public List<Game> returnGames() {
        return this.games;
    }

    public void returnResults() {
        System.out.println(this.games.toString());
    }

    public void getStreak() {
        System.out.println("current streak: " + this.streak);
    }

    public boolean checkForStreak(String currentSymbol) {
        boolean holdStreak = true;

        for (String symbol : streak) {
            if (!symbol.equals(currentSymbol)) {
                holdStreak = false;
                System.out.println(this.streak);
                break;
            }
        }

        return holdStreak;
    }

    public void clearStreak() {
        this.streak.clear();
    }

}
