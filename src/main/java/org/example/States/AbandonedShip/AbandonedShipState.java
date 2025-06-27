package org.example.States.AbandonedShip;

import java.beans.PropertyChangeSupport;

import org.example.AdventureCard.AbandonedShip;
import org.example.Game;
import org.example.GameState;

/**
 * Abstract base class for all states related to the Abandoned Ship adventure.
 * This class provides common functionality and properties shared by all
 * abandoned ship-related game states.
 */
public abstract class AbandonedShipState extends GameState {
    protected AbandonedShip card;
    protected int playerWhoChoose;
    protected PropertyChangeSupport propertyChangeSupport;

    /**
     * Constructs a new AbandonedShipState with the specified game instance.
     * Initializes the property change support for state change notifications.
     * 
     * @param game the current game instance
     */
    public AbandonedShipState(Game game) {
        super(game);
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    /**
     * Sets the index of the player who made the choice to land on the abandoned ship.
     * 
     * @param indexOfPlayer the index of the player who chose to land
     */
    public void setPlayerWhoChoose(int indexOfPlayer) {
        playerWhoChoose = indexOfPlayer;
    }

    /**
     * Gets the AbandonedShip adventure card associated with this state.
     * 
     * @return the abandoned ship card
     */
    public AbandonedShip getCard() {
        return card;
    }

    /**
     * Gets the property change support for state change notifications.
     * 
     * @return the property change support instance
     */
    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }
}
