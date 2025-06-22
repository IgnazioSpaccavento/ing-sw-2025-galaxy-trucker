package org.example.States.AbandonedShip;

import org.example.AdventureCard.AbandonedShip;
import org.example.Game;
import org.example.GameState;

public abstract class AbandonedShipState extends GameState {
    protected AbandonedShip card;
    protected int playerWhoChoose;

    public AbandonedShipState(Game game) {
        super(game);
    }

    protected void setPlayerWhoChoose(int indexOfPlayer) {
        playerWhoChoose = indexOfPlayer;
    }

    public AbandonedShip getCard() {
        return card;
    }
}
