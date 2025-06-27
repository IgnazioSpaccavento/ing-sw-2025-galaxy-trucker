package org.example.States.Pirates;

import org.example.Game;
import org.example.GameState;

/**
 * Abstract base class for all Pirates states in the game.
 * This class provides the foundation for different phases of pirate encounters,
 * where players must decide whether to engage in combat or face the consequences
 * of their decisions.
 * 
 * <p>Pirates states handle various scenarios that can occur during pirate encounters, such as:
 * <ul>
 *   <li>Initial choice to attack or flee from pirates</li>
 *   <li>Cannon power declaration and combat preparation</li>
 *   <li>Small cannon fire attacks against defeated players</li>
 *   <li>Big cannon fire attacks with component destruction</li>
 *   <li>Resource management during pirate battles</li>
 *   <li>Consequence handling for defeated players</li>
 * </ul>
 * 
 * <p>Each concrete implementation of this class represents a specific phase of the
 * pirate encounter, with different mechanics and player interactions depending
 * on the current situation and combat outcome.
 * 
 * <p>Pirate encounters typically follow this sequence:
 * <ol>
 *   <li>Choice phase - decide to attack or flee</li>
 *   <li>Combat phase - declare cannon power and fight</li>
 *   <li>Consequence phase - defeated players face cannon fire</li>
 * </ol>
 * 
 * @author Game Development Team
 * @version 1.0
 * @since 2025
 */
public abstract class PiratesState extends GameState {

    /**
     * Constructs a new PiratesState for the given game.
     * Initializes the state with the game instance.
     * 
     * @param game the game instance this state belongs to
     * @throws IllegalArgumentException if the game is null
     */
    public PiratesState(Game game) {
        super(game);
    }

}
