package at.fhj.msd.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Session implements Serializable  {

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
