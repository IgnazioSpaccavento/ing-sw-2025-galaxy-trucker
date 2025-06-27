package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a structural module component that provides structural support for the ship.
 * This component serves as a basic building block for ship construction.
 */
public class StructuralModules extends Component{
    /**
     * Constructs a new StructuralModules with specified connection types and ID.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     */
    public StructuralModules(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }
}
