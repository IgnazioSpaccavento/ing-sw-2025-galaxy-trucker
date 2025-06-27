package org.example.States.OpenSpace;

import org.example.Game;
import org.example.GameState;

/**
 * Abstract base class for all Open Space states in the game.
 * This class provides the foundation for different phases of open space encounters,
 * where players navigate through empty space and may need to activate engines
 * or perform other space-related actions.
 * 
 * <p>Open Space states handle various scenarios that can occur when players
 * are traveling through empty space, such as:
 * <ul>
 *   <li>Engine activation for movement</li>
 *   <li>Resource management during space travel</li>
 *   <li>Coordination between players for group movement</li>
 *   <li>Handling of space-related events and challenges</li>
 * </ul>
 * 
 * <p>Each concrete implementation of this class represents a specific phase of the
 * open space encounter, with different mechanics and player interactions depending
 * on the current situation and game state.
 * 
 */
public abstract class OpenSpaceState extends GameState{

    /**
     * Constructs a new OpenSpaceState for the given game.
     * Initializes the state with the game instance.
     * 
     * @param game the game instance this state belongs to
     * @throws IllegalArgumentException if the game is null
     */
    public OpenSpaceState(Game game) {
        super(game);
    }

}
