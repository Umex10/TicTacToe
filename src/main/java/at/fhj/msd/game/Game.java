package at.fhj.msd.game;

import java.io.Serializable;
import java.util.Random;

import javafx.scene.control.Button;

public class Game implements Serializable {

    private GamePlayer gamePlayer1;
    private GamePlayer gamePlayer2;

    public GamePlayer currentPlayer;
    private Button[][] btnArray;

    public boolean isWin;
    public boolean isTie;
    private GamePlayer winner;
    private GamePlayer looser;

    public Game(Button[][] btnArray) {
        this.btnArray = btnArray;
        this.winner = null;
        this.looser = null;

    }

    public int start() {
        Random rnd = new Random();
        return rnd.nextInt(2);
    }

    public GamePlayer getWinner() {
        return this.winner;
    }

    public GamePlayer getLooser() {
        return this.looser;
    }

    public void setWinner(GamePlayer gamePlayer) {

        if (gamePlayer == null) {
            this.winner = null;
            this.looser = null;
        }

        this.winner = gamePlayer;
        if (this.gamePlayer1.equals(gamePlayer)) {
            this.looser = this.gamePlayer2;
        } else {
            this.looser = this.gamePlayer1;
        }
    }

    public void setGamePlayer(GamePlayer gamePlayer1, GamePlayer gamePlayer2) {
        this.gamePlayer1 = gamePlayer1;
        this.gamePlayer2 = gamePlayer2;
    }

    public void setNewTurns() {
        if (this.gamePlayer1.getMyTurn()) {
            this.gamePlayer1.setMyTurn(false);
            this.gamePlayer2.setMyTurn(true);
            this.currentPlayer = this.gamePlayer2;
        } else {
            this.gamePlayer1.setMyTurn(true);
            this.currentPlayer = this.gamePlayer1;
            this.gamePlayer2.setMyTurn(false);
        }

    }

    public boolean checkWin(GamePlayer gamePlayer) {

        int[][][] solution = {
                // row 0
                {
                        { 0, 0 },
                        { 0, 1 },
                        { 0, 2 }
                },
                // row 1
                {
                        { 1, 0 },
                        { 1, 1 },
                        { 1, 2 }
                },
                // row 2
                {
                        { 2, 0 },
                        { 2, 1 },
                        { 2, 2 }
                },
                // column 0
                {
                        { 0, 0 },
                        { 1, 0 },
                        { 2, 0 }
                },
                // column 1
                {
                        { 0, 1 },
                        { 1, 1 },
                        { 2, 1 }
                },
                // column 2
                {
                        { 0, 2 },
                        { 1, 2 },
                        { 2, 2 }
                },
                // diagonal 1
                {
                        { 0, 0 },
                        { 1, 1 },
                        { 2, 2 }
                },
                // diagonal 2
                {
                        { 0, 2 },
                        { 1, 1 },
                        { 2, 0 }
                }

        };
        boolean win = true;
        for (int i = 0; i < solution.length; i++) {
            win = true;
            for (int j = 0; j < solution[i].length; j++) {
                int row = solution[i][j][0];
                int column = solution[i][j][1];
                if (!btnArray[row][column].getText().equals(gamePlayer.getSymbol())) {
                    win = false;
                    this.isWin = false;
                }

            }
            if (win) {
                this.isWin = true;
                this.isTie = false;
                this.setWinner(gamePlayer);
                return win;
            }

        }
        return win;

    }

    public boolean checkTie() {
        boolean tie = true;
        for (int i = 0; i < btnArray.length; i++) {
            for (int j = 0; j < btnArray[i].length; j++) {
                if (btnArray[i][j].getText().isEmpty()) {
                    tie = false;
                    this.isTie = false;
                }
            }

        }
        if (tie) {
            this.isWin = false;
            this.isTie = true;
            this.setWinner(null);
        }

        return tie;

    }

    public void updateGame() {

        System.out.println("Real Player was called!");

        if (this.checkWin(this.currentPlayer)) {
            this.setWinner(this.currentPlayer);

        }

        else if (this.checkTie()) {
            this.setWinner(null);
        }

        this.setNewTurns();

    }

}
