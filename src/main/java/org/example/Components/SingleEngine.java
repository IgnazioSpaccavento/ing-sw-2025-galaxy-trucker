package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a single engine component that provides propulsion for the ship.
 * This component cannot be rotated as engines have fixed orientations.
 */
public class SingleEngine extends Component{
    /**
     * Constructs a new SingleEngine with specified connection types and ID.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public SingleEngine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    /**
     * Overrides the rotation method to prevent engines from being rotated.
     * Engines have fixed orientations and cannot be rotated.
     * 
     * @throws IllegalCallerException always thrown as engines cannot rotate
     */
    @Override
    public void shiftClockWise90(){
        throw new IllegalCallerException("Engines can't rotate!");
    }

}
