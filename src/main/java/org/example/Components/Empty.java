package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents an empty component slot that can be placed on the ship.
 * This component serves as a placeholder for empty spaces on the ship board.
 * 
 */
public class Empty extends Component {

    /**
     * Constructs a new Empty component with specified connection types and ID.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public Empty(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }
}