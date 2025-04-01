package org.example.AdventureCard;

import org.example.*;

import java.util.List;

public abstract class AdventureCard {
    private int playerWhoChose;

    public abstract void playCard(Game game);
    public abstract void nextState();
    public abstract void endCard();

    public void setPlayerWhoChose(int playerWhoChose){
        this.playerWhoChose = playerWhoChose;
    }

    public int getPlayerWhoChose(){return this.playerWhoChose;}
}
