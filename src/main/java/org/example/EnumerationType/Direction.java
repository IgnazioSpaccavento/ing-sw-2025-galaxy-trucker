package org.example.EnumerationType;

/**
 * Enumeration representing the four cardinal directions on the ship.
 * Each direction has a numeric value (0-3) representing clockwise rotation
 * starting from FRONT (0).
 */
public enum Direction {
    /** Front direction - represents the forward direction (0) */
    FRONT(0), 
    /** Right direction - represents the right direction (1) */
    RIGHT(1), 
    /** Back direction - represents the backward direction (2) */
    BACK(2), 
    /** Left direction - represents the left direction (3) */
    LEFT(3);

    /** The numeric value representing this direction (0-3) */
    private final int direction;

    /**
     * Constructs a Direction with the specified numeric value.
     * 
     * @param dir the numeric value for this direction (0-3)
     */
    Direction(int dir){
        direction = dir;
    }

    /**
     * Returns the numeric value representing this direction.
     * 
     * @return the direction value (0-3)
     */
    public int getDirection(){
        return direction;
    }
}
