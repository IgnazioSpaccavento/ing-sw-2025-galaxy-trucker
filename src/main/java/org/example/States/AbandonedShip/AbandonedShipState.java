package org.example.States.AbandonedShip;

import java.beans.PropertyChangeSupport;

import org.example.AdventureCard.AbandonedShip;
import org.example.Game;
import org.example.GameState;

public abstract class AbandonedShipState extends GameState {
    protected AbandonedShip card;
    protected int playerWhoChoose;
    protected PropertyChangeSupport propertyChangeSupport;

    public AbandonedShipState(Game game) {
        super(game);
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    public void setPlayerWhoChoose(int indexOfPlayer) {
        playerWhoChoose = indexOfPlayer;
    }

    public AbandonedShip getCard() {
        return card;
    }

    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }
}
