package org.example.AdventureCard.ExternalAttack;

import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;

/**
 * Represents a meteor attack in the game.
 * This class encapsulates the properties of a meteor attack, including
 * its direction and dimension (size).
 */
public class Meteor {
    private final Direction direction;
    private final Dimension dim;

    /**
     * Constructs a new Meteor with the specified direction and dimension.
     * 
     * @param direction the direction from which the meteor originates
     * @param dim the dimension (size) of the meteor
     */
    public Meteor(Direction direction, Dimension dim){
        this.dim = dim;
        this.direction = direction;
    }

    /**
     * Gets the direction of the meteor.
     * 
     * @return the direction from which the meteor originates
     */
    public Direction getDirection(){
        return this.direction;
    }
    
    /**
     * Gets the dimension (size) of the meteor.
     * 
     * @return the dimension of the meteor
     */
    public Dimension getDimension(){
        return this.dim;
    }

}
