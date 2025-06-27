package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a double cannon component that provides enhanced offensive capabilities.
 * This component offers superior firepower compared to single cannons.
 */
public class DoubleCannon extends Component{
    /**
     * Constructs a new DoubleCannon with specified connection types and ID.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public DoubleCannon(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);

    }
}
