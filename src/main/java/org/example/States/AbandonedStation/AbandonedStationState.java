package org.example.States.AbandonedStation;

import org.example.Game;
import org.example.GameState;

public abstract class AbandonedStationState extends GameState {
    private static int landingPlayer = -1;

    public AbandonedStationState(Game game) {
        super(game);
    }

    public void setLandingPlayer(int landingPlayer){
        this.landingPlayer = landingPlayer;
    }

    public int getLandingPlayer(){return landingPlayer;}
}

