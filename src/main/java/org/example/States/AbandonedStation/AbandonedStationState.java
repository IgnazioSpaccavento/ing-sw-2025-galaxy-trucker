package org.example.States.AbandonedStation;

import org.example.Game;
import org.example.GameState;

public abstract class AbandonedStationState extends GameState {
    private int landingPlayer = -1;

    public AbandonedStationState(Game game) {
        super(game);
    }

    public void setLandingPlayer(int landingPlayer){
        this.landingPlayer = landingPlayer;
    }

    public int getLandingPlayer(){return landingPlayer;}
    
    @Override
    public void populateStateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
        // AbandonedStationState implementazione di default - nessuna informazione specifica da aggiungere
    }
}

