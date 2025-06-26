package org.example.States.AbandonedStation;

import java.beans.PropertyChangeSupport;

import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;

public abstract class AbandonedStationState extends GameState {
    private int landingPlayer = -1;
    protected PropertyChangeSupport propertyChangeSupport;

    public AbandonedStationState(Game game) {
        super(game);
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    public void setLandingPlayer(int landingPlayer){
        this.landingPlayer = landingPlayer;
    }
    public int getLandingPlayer(){return landingPlayer;}

    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
    }
}

