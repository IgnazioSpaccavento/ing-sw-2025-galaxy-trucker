package org.example.AdventureCard;

import org.example.Game;

public abstract class AdventureCard {
    protected int id;
    protected int level;
    
    public AdventureCard(int id, int level) {
        this.id = id;
        this.level = level;
    }
    
    public int getId() {
        return id;
    }
    
    public int getLevel() {
        return level;
    }
    
    public abstract void playCard(Game game);
    public abstract void nextState();
    public abstract void endCard();
    public abstract void nextPlayer();
}
