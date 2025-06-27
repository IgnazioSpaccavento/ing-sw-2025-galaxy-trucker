package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a component that cannot be placed on the ship.
 * This component serves as a marker for invalid placement positions.
 */
public class NotPlaceble extends Component {

    /**
     * Constructs a new NotPlaceble component with specified connection types and ID.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public NotPlaceble(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }
}



