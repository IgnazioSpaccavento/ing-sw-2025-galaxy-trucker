package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a single cannon component that provides offensive capabilities.
 * This component can be used for combat encounters.
 */
public class SingleCannon extends Component{
    /**
     * Constructs a new SingleCannon with specified connection types and ID.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public SingleCannon(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }
}
