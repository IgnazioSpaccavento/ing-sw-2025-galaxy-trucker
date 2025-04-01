package org.example.AdventureCard;

import org.example.*;

import java.awt.*;
import java.util.List;

public abstract class AdventureCard {
    boolean outcome = false;
    private int playerWhoChose;

    public abstract void playCard(Game game);
    public abstract void nextState();
    public abstract void endCard();

    public abstract void stepBack(Player player);

    public void setOutcome(boolean outcome) {this.outcome = outcome;}

    public int getPlayerWhoChose() {return playerWhoChose;}

    public void setPlayerWhoChose(int currentPlayer) {this.playerWhoChose = currentPlayer;}
}
