package org.example.States.CombatZone;

import org.example.AdventureCard.CombatZone;
import org.example.Game;
import org.example.GameState;

/**
 * Abstract base class for all Combat Zone states in the game.
 * This class provides the foundation for different phases of combat zone encounters,
 * where players must face various challenges and penalties based on their ship's capabilities.
 * 
 * <p>Combat Zone states are triggered by Combat Zone adventure cards and typically involve:
 * <ul>
 *   <li>Player ranking based on ship capabilities (cannon power, engine power, astronaut count)</li>
 *   <li>Penalty assignment to the weakest players</li>
 *   <li>Resource management and component selection</li>
 *   <li>State transitions based on player actions</li>
 * </ul>
 * 
 * <p>Each concrete implementation of this class represents a specific phase of the combat zone
 * encounter, such as cannon power declaration, engine power declaration, astronaut selection,
 * or penalty execution.
 * 
 * @author Game Development Team
 * @version 1.0
 * @since 2025
 */
public abstract class CombatZoneState extends GameState{

    /** The Combat Zone adventure card that triggered this state */
    public CombatZone card;

    /**
     * Constructs a new CombatZoneState for the given game and combat zone card.
     * Initializes the state with the game instance and the combat zone card that triggered it.
     * 
     * @param game the game instance this state belongs to
     * @param card the combat zone card that triggered this state
     * @throws IllegalArgumentException if the game or card is null
     */
    public CombatZoneState(Game game, CombatZone card){
        super(game);
        this.card = card;
    }
}
