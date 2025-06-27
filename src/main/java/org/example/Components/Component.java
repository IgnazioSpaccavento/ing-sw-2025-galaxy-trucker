package org.example.Components;

import java.io.Serializable;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

/**
 * Abstract base class representing a ship component in the game.
 * Each component has connection types on four sides (front, left, right, back)
 * and can be rotated and discovered during gameplay.
 */
public abstract class Component implements Serializable {
    /** Connection type on the front side of the component */
    protected ConnectionType front;
    /** Connection type on the left side of the component */
    protected ConnectionType left;
    /** Connection type on the right side of the component */
    protected ConnectionType right;
    /** Connection type on the back side of the component */
    protected ConnectionType back;
    /** Current rotation state of the component (0-3, representing 0°, 90°, 180°, 270°) */
    protected int rotated;
    /** Unique identifier for this component */
    private int id;
    /** Whether the component is currently covered (hidden) or discovered */
    private boolean covered;

    /**
     * Constructs a new Component with specified connection types and ID.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public Component(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id){
        this.front = front;
        this.left = left;
        this.right = right;
        this.back = back;
        this.id = id;
        this.covered = true;
        rotated = 0;
    }

    /**
     * Rotates the component 90 degrees clockwise by shifting connection types.
     * Updates the rotation counter accordingly.
     */
    public void shiftClockWise90(){
        ConnectionType temp = front;
        front = left;
        left = back;
        back = right;
        right = temp;
        rotated = (rotated + 1) % 4;
    }
    
    /**
     * Discovers the component, making it visible to players.
     */
    public void discoverComponent() {
        covered = false;
    }

    /**
     * Returns whether the component is currently covered (hidden).
     * 
     * @return true if the component is covered, false otherwise
     */
    public boolean getCovered() {return this.covered;}
    
    /**
     * Returns the unique identifier of this component.
     * 
     * @return the component ID
     */
    public int getId() {return id;}
    
    /**
     * Returns the connection type on the front side.
     * 
     * @return the front connection type
     */
    public ConnectionType getFront() {
        return front;
    }
    
    /**
     * Returns the connection type on the left side.
     * 
     * @return the left connection type
     */
    public ConnectionType getLeft() {
        return left;
    }
    
    /**
     * Returns the connection type on the right side.
     * 
     * @return the right connection type
     */
    public ConnectionType getRight() {
        return right;
    }
    
    /**
     * Returns the connection type on the back side.
     * 
     * @return the back connection type
     */
    public ConnectionType getBack() {
        return back;
    }
    
    /**
     * Returns the connection type for a specified direction.
     * 
     * @param direction the direction to get the connection type for
     * @return the connection type for the specified direction
     */
    public ConnectionType getConnectionType(Direction direction) {
        return switch (direction) {
            case LEFT -> left;
            case RIGHT -> right;
            case BACK -> back;
            default -> front;
        };
    }

    /**
     * Compares this component with another object for equality.
     * Two components are considered equal if they have the same ID.
     * 
     * @param obj the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Component component = (Component) obj;
        return id == component.id;
    }

    /**
     * Returns a hash code for this component based on its ID.
     * 
     * @return the hash code for this component
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
