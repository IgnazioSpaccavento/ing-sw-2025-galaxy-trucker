package org.example.AdventureCard;

import org.example.Game;
import java.util.Map;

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

    public void setLevel(int level){
        this.level = level;
    }
    
    public abstract void playCard(Game game);
    public abstract void nextState();
    
    /**
     * Metodo polimorfico per creare i dati specifici della carta per il DTO
     * Ogni sottoclasse implementa questo metodo per fornire i propri dati specifici
     */
    public abstract Map<String, Object> createSpecificData();
}
