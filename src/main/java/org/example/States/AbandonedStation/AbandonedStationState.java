package org.example.States.AbandonedStation;

import org.example.GameState;

public abstract class AbandonedStationState extends GameState {
    int landingPlayer;

    public void setLandingPlayer(int landingPlayer){
        this.landingPlayer = landingPlayer;
    }

    public int getLandingPlayer(){return this.landingPlayer;}
}

