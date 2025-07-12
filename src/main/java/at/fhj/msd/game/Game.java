package at.fhj.msd.game;

import java.io.Serializable;
import java.util.Random;

import javafx.scene.control.Button;

public class Game implements Serializable {

    private String symbolX;
    private String symbolO;
    private String currentSymbol;
    private Button[][] btnArray;
    private String winner;
    private String looser;

    public Game(Button[][] btnArray) {
        this.symbolX = "X";
        this.symbolO = "O";
        this.currentSymbol = symbolX;
        this.btnArray = btnArray;
        this.winner = "None";
        this.looser = "None";

    }

    public String getCurrentSymbol() {
        return this.currentSymbol;
    }

    public void setCurrentSymbol() {
        if (this.currentSymbol.equals(symbolX)) {
            this.currentSymbol = symbolO;
        } else {
            this.currentSymbol = symbolX;
        }
    }

    public String getWinner() {
        return this.winner;
    }

    public String getLooser() {
        return this.looser;
    }

    public void setWinner(String currentSymbol) {

        this.winner = currentSymbol;
        if (currentSymbol.equals(symbolX)) {
            this.looser = symbolO;
        } else {
            this.looser = symbolX;
        }

    }

    public boolean checkWin(String currentSymbol) {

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
                if (!btnArray[row][column].getText().equals(this.currentSymbol)) {
                    win = false;
                }

            }
            if (win) {
                this.winner = currentSymbol;
                if (currentSymbol.equals(symbolX)) {
                    this.looser = symbolO;
                } else {
                    this.looser = symbolX;
                }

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
                }
            }
        }

        return tie;

    }

}
