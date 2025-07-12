package at.fhj.msd.game;

import java.util.ArrayList;
import java.util.List;

public class Session {

    private List<Game> games;
    private List<String> winners;
    private List<String> streak;

    public Session() {
        this.games = new ArrayList<>();
        this.winners = new ArrayList<>();
        this.streak = new ArrayList<>();
    }

    public void addGame(Game game) {
        this.games.add(game);
    }

    public void addWinner(String symbol) {
        this.winners.add(symbol);
    }

    public void addToStreak(String symbol) {
        this.streak.add(symbol);
    }

    public void getGames() {
        System.out.println("current games: " + this.games);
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
