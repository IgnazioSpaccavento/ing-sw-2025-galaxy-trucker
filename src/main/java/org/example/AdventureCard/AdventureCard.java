package org.example.AdventureCard;

import org.example.*;

import java.util.List;

public abstract class AdventureCard {

    public abstract void playCard(Game game);
    public abstract void nextState();
    public abstract void playerWhoChose(int playerWhoChose);
    public abstract void endCard();
}
