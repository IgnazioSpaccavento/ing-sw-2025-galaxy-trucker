package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a vital support component that provides life support for specific alien types.
 * This component is associated with a particular alien color and provides essential support.
 */
public class VitalSupport extends Component{
    /** The color of the alien that this vital support component is designed for */
    private final Color alienColor;

    /**
     * Constructs a new VitalSupport with specified connection types, ID, and alien color.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     * @param alienColor the color of the alien this component supports
     */
    public VitalSupport(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, Color alienColor) {
        super(front, left, right, back, id);
        this.alienColor = alienColor;
    }

    /**
     * Returns the color of the alien that this vital support component is designed for.
     * 
     * @return the alien color this component supports
     */
    public Color getAlienColor() {
        return alienColor;
    }
}
