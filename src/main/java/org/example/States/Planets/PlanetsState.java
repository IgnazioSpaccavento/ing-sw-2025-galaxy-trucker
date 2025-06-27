package org.example.States.Planets;

import java.beans.PropertyChangeSupport;
import java.util.HashMap;

import org.example.AdventureCard.Planets;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

/**
 * Abstract base class for all Planets states in the game.
 * This class provides the foundation for different phases of planet encounters,
 * where players can land on planets and manage cargo resources.
 * 
 * <p>Planets states handle various scenarios that can occur during planet encounters, such as:
 * <ul>
 *   <li>Planet selection and landing decisions</li>
 *   <li>Cargo management and resource trading</li>
 *   <li>Player coordination for planet exploration</li>
 *   <li>Time management during planet visits</li>
 *   <li>Resource allocation and inventory management</li>
 * </ul>
 * 
 * <p>Each concrete implementation of this class represents a specific phase of the
 * planet encounter, with different mechanics and player interactions depending
 * on the current situation and planet type.
 * 
 * <p>Planet encounters typically follow this sequence:
 * <ol>
 *   <li>Landing phase - players choose which planet to land on</li>
 *   <li>Cargo phase - players manage cargo and resources</li>
 *   <li>Departure phase - players coordinate to leave the planet</li>
 * </ol>
 * 
 * 
 */
public abstract class PlanetsState extends GameState {
    /** Map tracking each player's planet choice (player -> planet index) */
    protected HashMap<Player, Integer> choices;
    /** Reference to the Planets card that created this state */
    protected Planets card;
    /** Property change support for notifying listeners of state changes */
    protected PropertyChangeSupport propertyChangeSupport;

    /**
     * Constructs a new PlanetsState for the given game and card.
     * Initializes the state with the game instance and planets card.
     * 
     * @param game the game instance this state belongs to
     * @param card the Planets card that created this state
     * @throws IllegalArgumentException if any parameter is null
     */
    public PlanetsState(Game game, Planets card) {
        super(game);
        this.card = card;
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    /**
     * Gets the property change support for this state.
     * 
     * @return the PropertyChangeSupport instance
     */
    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }
}
