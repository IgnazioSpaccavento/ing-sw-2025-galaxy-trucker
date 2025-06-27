package org.example.AdventureCard;

import java.util.Map;

import org.example.Game;

/**
 * Abstract base class for all adventure cards in the game.
 * Adventure cards represent various challenges and opportunities that players can encounter
 * during their space exploration journey.
 */
public abstract class AdventureCard {
    protected Game game;
    protected int id;
    protected int level;
    
    /**
     * Constructs a new AdventureCard with the specified identifier and level.
     * 
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public AdventureCard(int id, int level) {
        this.id = id;
        this.level = level;
    }
    
    /**
     * Gets the unique identifier of this adventure card.
     * 
     * @return the card's unique identifier
     */
    public int getId() {
        return id;
    }
    
    /**
     * Gets the level/difficulty of this adventure card.
     * 
     * @return the card's level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Sets the level/difficulty of this adventure card.
     * 
     * @param level the new level to set
     */
    public void setLevel(int level){
        this.level = level;
    }
    
    /**
     * Initiates the adventure card's gameplay sequence.
     * This method must be implemented by subclasses to define the specific
     * behavior when the card is played.
     * 
     * @param game the current game instance
     */
    public abstract void playCard(Game game);
    
    /**
     * Transitions to the next state in the adventure card's sequence.
     * This method must be implemented by subclasses to handle state transitions
     * during the adventure.
     */
    public abstract void nextState();
    
    /**
     * Creates a map containing the specific data for this adventure card.
     * This method must be implemented by subclasses to provide their specific
     * data for DTO (Data Transfer Object) purposes.
     * 
     * @return a map containing the adventure-specific data
     */
    public abstract Map<String, Object> createSpecificData();
}
