package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a shield component that provides protection for the ship.
 * This component has directional protection that can be rotated.
 *
 */
public class Shield extends Component{
    /** First direction of shield protection (0-3 representing cardinal directions) */
    int dir1;
    /** Second direction of shield protection (0-3 representing cardinal directions) */
    int dir2;
    
    /**
     * Constructs a new Shield with specified connection types and ID.
     * Initializes shield directions to front (0) and right (1).
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public Shield(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
        this.dir1 = 0;
        this.dir2 = 1;
    }

    /**
     * Rotates the shield 90 degrees clockwise, updating both connection types
     * and shield protection directions.
     */
    @Override
    public void shiftClockWise90(){
        ConnectionType temp = this.front;
        this.front = this.left;
        this.left = this.back;
        this.back = this.right;
        this.right = temp;

        this.dir1 = (this.dir1 + 1) % 4;
        this.dir2 = (this.dir2 + 1) % 4;

        rotated = (rotated + 1) % 4;
    }

    /**
     * Returns the first direction of shield protection.
     * 
     * @return the first protection direction (0-3)
     */
    public int getDir1() {return this.dir1;}

    /**
     * Returns the second direction of shield protection.
     * 
     * @return the second protection direction (0-3)
     */
    public int getDir2() {return this.dir2;}

    /**
     * Sets the first direction of shield protection.
     * 
     * @param dir1 the new first protection direction (0-3)
     */
    public void setDir1(int dir1) {
        this.dir1 = dir1;
    }

    /**
     * Sets the second direction of shield protection.
     * 
     * @param dir2 the new second protection direction (0-3)
     */
    public void setDir2(int dir2) {
        this.dir2 = dir2;
    }
}
