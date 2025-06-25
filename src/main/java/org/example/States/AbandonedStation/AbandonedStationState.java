package org.example.States.AbandonedStation;

import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

import java.util.ArrayList;
import java.util.List;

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
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
    }
}

