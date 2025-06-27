package org.example.States.Slavers;

import java.beans.PropertyChangeSupport;

import org.example.Game;
import org.example.GameState;

/**
 * Abstract base class for all Slavers states in the game.
 * This class provides the foundation for different phases of slaver encounters,
 * where players must decide whether to fight or flee from slaver ships.
 * 
 * <p>Slavers states handle various scenarios that can occur during slaver encounters, such as:
 * <ul>
 *   <li>Initial decision to attack or flee from slavers</li>
 *   <li>Cannon power declaration and battery management</li>
 *   <li>Combat resolution and victory/defeat consequences</li>
 *   <li>Astronaut loss management after defeat</li>
 *   <li>Resource allocation for combat scenarios</li>
 * </ul>
 * 
 * <p>Each concrete implementation of this class represents a specific phase of the
 * slaver encounter, with different mechanics and player interactions depending
 * on the current situation and player decisions.
 * 
 * <p>Slaver encounters typically follow this sequence:
 * <ol>
 *   <li>Choice phase - players decide to attack or flee</li>
 *   <li>Combat phase - players declare cannon power and engage in battle</li>
 *   <li>Consequences phase - players manage losses after defeat</li>
 * </ol>
 * 
 * <p>This state system provides a risk-reward mechanism where players must
 * balance potential rewards against the risk of losing resources and time.
 * 
 * @author Game Development Team
 * @version 1.0
 * @since 2025
 */
public abstract class SlaversState extends GameState {
    /** Property change support for notifying listeners of state changes */
    protected PropertyChangeSupport support = new PropertyChangeSupport(this);

    /**
     * Constructs a new SlaversState for the given game.
     * Initializes the state with the game instance and property change support.
     * 
     * @param game the game instance this state belongs to
     * @throws IllegalArgumentException if game parameter is null
     */
    public SlaversState(Game game) {
        super(game);
    }

    /**
     * Gets the property change support for this state.
     * 
     * @return the PropertyChangeSupport instance
     */
    public PropertyChangeSupport getSupport() {
        return support;
    }
}