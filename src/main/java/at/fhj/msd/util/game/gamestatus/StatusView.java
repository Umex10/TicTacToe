package at.fhj.msd.util.game.gamestatus;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class StatusView {

    @FXML
    public Label lblTurn, lblPlayerScore, lblVariablePlayerScore, lblTieScore,
            lblCurrentStreak, lblLongestStreak;

    public StatusView(Label lblTurn, Label lblPlayerScore, Label lblVariablePlayerScore,
                      Label lblTieScore, Label lblCurrentStreak,
                      Label lblLongestStreak) {

        this.lblTurn = lblTurn;
        this.lblPlayerScore = lblPlayerScore;
        this.lblVariablePlayerScore = lblVariablePlayerScore;
        this.lblTieScore = lblTieScore;
        this.lblCurrentStreak = lblCurrentStreak;
        this.lblLongestStreak = lblLongestStreak;
    }
}
