package at.fhj.msd.game.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import at.fhj.msd.model.LeaderboardObject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Utility class for managing the leaderboard data in the TicTacToe application.
 * <p>
 * Stores the leaderboard as an observable list for UI binding and provides
 * static methods
 * to get and set the leaderboard entries. Used for synchronizing leaderboard
 * data between
 * server, client, and UI components.
 */
public class LeaderboardManager implements Serializable {

    private static final ObservableList<LeaderboardObject> leaderboardList = FXCollections.observableArrayList();

    /**
     * Returns a copy of the current leaderboard as a standard list.
     * <p>
     * Useful for serialization, server communication, or non-UI logic.
     *
     * @return a new {@link List} containing all leaderboard entries
     */
    public static List<LeaderboardObject> getLeaderboardList() {
        return new ArrayList<>(leaderboardList);
    }

    /**
     * Replaces the current leaderboard with the provided list.
     * <p>
     * Clears the existing entries and adds all from the new list.
     * Triggers UI updates if bound to a JavaFX TableView or similar.
     *
     * @param newList the new leaderboard entries to set
     */
    public static void setLeaderboardList(List<LeaderboardObject> newList) {
        leaderboardList.clear();
        leaderboardList.setAll(newList);
    }

}
