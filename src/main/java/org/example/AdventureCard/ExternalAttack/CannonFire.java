package org.example.AdventureCard.ExternalAttack;

import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;

/**
 * Represents a cannon fire attack in the game.
 * This class encapsulates the properties of a cannon fire attack, including
 * its direction and dimension (size).
 */
public class CannonFire {
    private final Direction direction;
    private final Dimension dim;

    /**
     * Constructs a new CannonFire with the specified direction and dimension.
     * 
     * @param direction the direction from which the cannon fire originates
     * @param dim the dimension (size) of the cannon fire
     */
    public CannonFire(Direction direction, Dimension dim){
        this.dim = dim;
        this.direction = direction;
    }

    /**
     * Gets the direction of the cannon fire.
     * 
     * @return the direction from which the cannon fire originates
     */
    public Direction getDirection(){
        return this.direction;
    }
    
    /**
     * Gets the dimension (size) of the cannon fire.
     * 
     * @return the dimension of the cannon fire
     */
    public Dimension getDimension(){
        return this.dim;
    }
}
