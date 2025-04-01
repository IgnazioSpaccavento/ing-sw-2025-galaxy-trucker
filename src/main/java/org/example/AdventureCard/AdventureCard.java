package org.example.AdventureCard;

import org.example.*;

import java.awt.*;
import java.util.List;

public abstract class AdventureCard {
    boolean outcome = false;
    int currentPlayer = 0;

    public abstract void playCard(Game game);
    public abstract void nextState();
    public abstract void playerWhoChose(int playerWhoChose);
    public abstract void endCard();

    public abstract void stepBack(Player player);

    public void setOutcome(boolean outcome) {this.outcome = outcome;}

    public int getCurrentPlayer() {return currentPlayer;}

    public void setCurrentPlayer(int currentPlayer) {this.currentPlayer = currentPlayer;}
}
