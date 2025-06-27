package org.example.States.AbandonedStation;

import java.beans.PropertyChangeSupport;

import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;

/**
 * Abstract base class for all states related to the Abandoned Station adventure.
 * This class provides common functionality and properties shared by all
 * abandoned station-related game states.
 */
public abstract class AbandonedStationState extends GameState {
    protected PropertyChangeSupport propertyChangeSupport;

    /**
     * Constructs a new AbandonedStationState with the specified game instance.
     * Initializes the property change support for state change notifications.
     * 
     * @param game the current game instance
     */
    public AbandonedStationState(Game game) {
        super(game);
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    /**
     * Gets the property change support for state change notifications.
     * 
     * @return the property change support instance
     */
    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }

    /**
     * Populates the game state snapshot with current state information.
     * This method is overridden by subclasses to provide specific state data.
     * 
     * @param snapshot the game state snapshot to populate
     */
    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
    }
}

