package org.example.States.Smugglers;

import org.example.Game;
import org.example.GameState;

/**
 * Abstract base class for all Smugglers states in the game.
 * This class provides the foundation for different phases of smuggler encounters,
 * where players must decide whether to fight or flee from smuggler ships.
 * 
 * <p>Smugglers states handle various scenarios that can occur during smuggler encounters, such as:
 * <ul>
 *   <li>Initial decision to attack or flee from smugglers</li>
 *   <li>Cannon power declaration and battery management</li>
 *   <li>Combat resolution and victory/defeat consequences</li>
 *   <li>Victory spoils distribution and cargo management</li>
 *   <li>Resource allocation for combat scenarios</li>
 * </ul>
 * 
 * <p>Each concrete implementation of this class represents a specific phase of the
 * smuggler encounter, with different mechanics and player interactions depending
 * on the current situation and player decisions.
 * 
 * <p>Smuggler encounters typically follow this sequence:
 * <ol>
 *   <li>Choice phase - players decide to attack or flee</li>
 *   <li>Combat phase - players declare cannon power and engage in battle</li>
 *   <li>Victory phase - players collect spoils and manage cargo</li>
 *   <li>Defeat phase - players manage losses and penalties</li>
 * </ol>
 * 
 * <p>This state system provides a risk-reward mechanism where players must
 * balance potential rewards against the risk of losing resources and time.
 * Unlike other encounter types, smugglers offer both victory and defeat
 * consequences that affect cargo and ship components.
 * 
 * @author Game Development Team
 * @version 1.0
 * @since 2025
 */
public abstract class SmugglersState extends GameState {
    
    /**
     * Constructs a new SmugglersState for the given game.
     * Initializes the state with the game instance.
     * 
     * @param game the game instance this state belongs to
     * @throws IllegalArgumentException if game parameter is null
     */
    public SmugglersState(Game game) {
        super(game);
    }
}



