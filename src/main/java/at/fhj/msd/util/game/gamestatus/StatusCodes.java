package at.fhj.msd.util.game.gamestatus;

import java.io.Serializable;

import at.fhj.msd.client.Client;
import at.fhj.msd.game.dto.Information;

public class StatusCodes implements Serializable {

    private final Client client;
    private String gameID;
    private Information currentArray;
    private Information winOrTie;
    private Information winnerPlayer;
    private Information leaderboardWin;
    private Information leaderboardTie;
    private Information updateGame;
    private Information currentPlayer;
    private Information restartGame;

    public StatusCodes(Client client, String gameID) {
        this.client = client;
        this.gameID = gameID;
        this.currentArray = new Information(gameID, "GET_CURRENT_ARRAY");
        this.winOrTie = new Information(gameID, "GET_WIN_TIE_STATUS");
        this.winnerPlayer = new Information(gameID, "GET_WINNER");
        this.leaderboardWin = new Information(gameID, "UPDATE_LEADERBOARD_WIN");
        this.leaderboardTie = new Information(gameID, "UPDATE_LEADERBOARD_TIE");
        this.updateGame = new Information(gameID, "UPDATE_GAME");
        this.currentPlayer = new Information(gameID, "GET_CURRENT_GAMEPLAYER");
        this.restartGame = new Information(gameID, "RESTART_GAME");
    }

    public void setGameID(String gameID) {
        this.gameID = gameID;
        this.currentArray = new Information(gameID, "GET_CURRENT_ARRAY");
        this.winOrTie = new Information(gameID, "GET_WIN_TIE_STATUS");
        this.winnerPlayer = new Information(gameID, "GET_WINNER");
        this.leaderboardWin = new Information(gameID, "UPDATE_LEADERBOARD_WIN");
        this.leaderboardTie = new Information(gameID, "UPDATE_LEADERBOARD_TIE");
        this.updateGame = new Information(gameID, "UPDATE_GAME");
        this.currentPlayer = new Information(gameID, "GET_CURRENT_GAMEPLAYER");
        this.restartGame = new Information(gameID, "RESTART_GAME");
    }

    public void currentArrayRequest() {

        client.ask(currentArray);
    }

    public void winOrTieRequest() {

        client.ask(winOrTie);
    }

    public void WinnerRequest() {

        client.ask(winnerPlayer);
    }

    public void updateLeaderboardWinRequest() {

        client.ask(leaderboardWin);
    }

    public void updateLeaderboardTieRequest() {

        client.ask(leaderboardTie);
    }

    public void updateGameRequest() {
        client.ask(updateGame);
    }

    public void CurrentGameplayerRequest() {
        client.ask(currentPlayer);
    }

    public void restartGameRequest() {
        client.ask(restartGame);
    }

}