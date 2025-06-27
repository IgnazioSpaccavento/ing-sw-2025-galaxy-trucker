package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a cabin component that can hold astronauts and aliens.
 * This component manages the number of astronauts and tracks alien presence.
 */
public class Cabine extends Component {
    /** Number of astronauts currently in the cabin */
    private int numAstronauts;
    /** Whether a purple alien is present in the cabin */
    private boolean purpleAlien;
    /** Whether a brown alien is present in the cabin */
    private boolean brownAlien;
    /** Whether this is a central cabin */
    private final boolean isCentral;
    /** Whether the cabin is infected */
    private boolean infected;

    /**
     * Constructs a new Cabine with specified connection types, ID, and central status.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     * @param isCentral whether this is a central cabin
     */
    public Cabine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isCentral) {
        super(front, left, right, back, id);
        numAstronauts = 2;
        purpleAlien = false;
        brownAlien = false;
        this.isCentral = isCentral;
    }

    /**
     * Returns the number of astronauts currently in the cabin.
     * 
     * @return the number of astronauts
     */
    public int getNumAstronauts() {
        return numAstronauts;
    }

    /**
     * Adds an alien to the cabin based on the specified color.
     * Purple aliens are represented by Color.PINK, others are considered brown.
     * 
     * @param color the color of the alien to add
     */
    public void addAlien(Color color) {
        System.out.println("Adding alien of color: " + color);
        if(color.equals(Color.PINK)) {
            purpleAlien = true;
        } else {
            brownAlien = true;
        }
        numAstronauts = 1;
    }

    /**
     * Sets the number of astronauts in the cabin.
     * 
     * @param numAstronauts the new number of astronauts
     */
    public void setNumAstronauts(int numAstronauts) {
        this.numAstronauts = numAstronauts;
    }

    /**
     * Returns whether this is a central cabin.
     * 
     * @return true if this is a central cabin, false otherwise
     */
    public boolean getIsCentral(){
        return isCentral;
    }

    /**
     * Removes a specified number of astronauts from the cabin.
     * If aliens are present, they are also removed.
     * 
     * @param numAstronautToRemove the number of astronauts to remove
     */
    public void removeAstronaut(int numAstronautToRemove) {
        if(purpleAlien)
            purpleAlien = false;
        else if(brownAlien)
            brownAlien = false;

        numAstronauts = numAstronauts - numAstronautToRemove;
    }

    /**
     * Returns whether a purple alien is present in the cabin.
     * 
     * @return true if a purple alien is present, false otherwise
     */
    public boolean hasPurpleAlien(){return purpleAlien;}
    
    /**
     * Returns whether a brown alien is present in the cabin.
     * 
     * @return true if a brown alien is present, false otherwise
     */
    public boolean hasBrownAlien(){return brownAlien;}

    /**
     * Removes all aliens from the cabin and sets astronaut count to zero.
     */
    public void removeAlien(){
        brownAlien = false;
        purpleAlien = false;
        numAstronauts = 0;
    }
}