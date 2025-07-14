package at.fhj.msd.game;

import at.fhj.msd.model.Player;

public class GamePlayer {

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


}
