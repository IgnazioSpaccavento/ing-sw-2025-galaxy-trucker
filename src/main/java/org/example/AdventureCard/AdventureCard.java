package org.example.AdventureCard;

import org.example.Game;
import org.example.States.Planets.PlanetsState;

import java.util.Deque;

public abstract class AdventureCard {
    protected Game game;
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
    public abstract String showCard();
    public abstract String showInfo();
    public abstract void nextState();
}
