package at.fhj.msd.model;

import java.io.Serializable;

/**
 * Represents an entry in the leaderboard for the Tic Tac Toe application.
 * <p>
 * This class encapsulates player statistics such as matches played, wins,
 * losses,
 * ties, win rate, and streaks. It is used to track and display player
 * performance
 * on the leaderboard.
 * </p>
 * <p>
 * The {@code LeaderboardObject} class is serializable, allowing it to be
 * transferred
 * over the network or persisted as part of the game state.
 * </p>
 * <p>
 * A no-argument constructor is provided to facilitate JSON serialization and
 * deserialization,
 * enabling seamless integration with libraries like Gson
 * </p>
 */
public class LeaderboardObject implements Serializable {

    private static int globalPlace = 0;
    private int place;
    private String playerID;
    private String name;
    private int matchesPlayed;
    private int wins;
    private int losses;
    private String winrate;
    private int ties;
    private int currentStreak;
    private int longestStreak;

    public LeaderboardObject() {
        this.place = ++globalPlace;
        this.playerID = "";
        this.name = "";
        this.matchesPlayed = 0;
        this.wins = 0;
        this.losses = 0;
        this.winrate = "0%";
        this.ties = 0;
        this.currentStreak = 0;
        this.longestStreak = 0;
    }

    public LeaderboardObject(String playerID, String name) {
        this.place = ++globalPlace;
        this.playerID = playerID;
        this.name = name;
        this.matchesPlayed = 0;
        this.wins = 0;
        this.losses = 0;
        this.winrate = "0%";
        this.ties = 0;
        this.currentStreak = 0;
        this.longestStreak = 0;
    }

    public int getPlace() {
        return this.place;
    }

    public void setPlace(int place) {
        this.place = place;
    }

    public String getPlayerID() {
        return playerID;
    }

    public void setPlayerID(String playerID) {
        this.playerID = playerID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMatchesPlayed() {
        return matchesPlayed;
    }

    public void setMatchesPlayed(int matchesPlayed) {
        this.matchesPlayed = matchesPlayed;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public String getWinrate() {
        return winrate;
    }

    public void setWinrate(String winrate) {
        this.winrate = winrate;
    }

    public int getTies() {
        return ties;
    }

    public void setTies(int ties) {
        this.ties = ties;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public void updateStats(String gameResult) {
        System.out.println("Updating stats");

        matchesPlayed++;

        if (gameResult.equals("WIN")) {
            wins++;
            currentStreak++;
            if (currentStreak > longestStreak) {
                longestStreak = currentStreak;
            }
        } else if (gameResult.equals("TIE")) {
            ties++;
            currentStreak = 0;
        } else {
            losses++;
            currentStreak = 0;
        }

        double winrateNumber = (double) wins / matchesPlayed;
        winrate = String.format("%.2f%%", winrateNumber * 100);

    }

    @Override
    public String toString() {
        return String.format("PlayerID: %s; Name: %s; Matches played: %d", getPlayerID(), getName(),
                getMatchesPlayed());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof LeaderboardObject))
            return false;
        LeaderboardObject other = (LeaderboardObject) obj;
        return this.playerID.equals(other.playerID) &&
                this.name.equals(other.name) &&
                this.matchesPlayed == other.matchesPlayed &&
                this.wins == other.wins &&
                this.losses == other.losses &&
                this.winrate.equals(other.winrate) &&
                this.ties == other.ties &&
                this.currentStreak == other.currentStreak &&
                this.longestStreak == other.longestStreak;
    }
}
