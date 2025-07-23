package at.fhj.msd.game.engine;

import java.io.Serializable;

import at.fhj.msd.game.strategy.MoveStrategy;
import at.fhj.msd.model.Player;

/**
 * Represents a player participating in a game.
 * <p>
 * A {@code GamePlayer} holds all relevant information for a game session,
 * including:
 * the associated {@link Player} object, their game symbol (e.g., "X" or "O"),
 * a move strategy if applicable (e.g., for robots), and whether it's currently
 * their turn.
 * </p>
 */
public class GamePlayer implements Serializable {

    private Player player;
    private String symbol;
    private MoveStrategy moveStrategy;
    private boolean myTurn;

    public GamePlayer(Player player, String symbol, MoveStrategy moveStrategy, Boolean myTurn) {
        this.player = player;
        this.symbol = symbol;
        this.moveStrategy = moveStrategy;
        this.myTurn = myTurn;
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getSymbol() {
        return this.symbol;
    }

    public MoveStrategy getMoveStrategy() {
        return this.moveStrategy;
    }

    public boolean getMyTurn() {
        return this.myTurn;
    }

    public void setMyTurn(boolean myTurn) {
        this.myTurn = myTurn;
    }

    public void makeTurn() {

    }

    @Override
    public String toString() {
        if (this.moveStrategy == null) {
            return String.format("GAMEPLAYER --- Player name: %s", this.player.getName());
        } else {
            return String.format("GAMEPLAYER --- Robot");
        }
    }

}
