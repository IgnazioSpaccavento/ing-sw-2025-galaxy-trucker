package org.example.AdventureCard;

import org.example.*;

import java.util.List;

public abstract class AdventureCard {


    public abstract void playCard(Game game, GameController controller);

    public abstract void nextState();
}
