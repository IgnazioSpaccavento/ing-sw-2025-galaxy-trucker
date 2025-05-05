package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

public class VitalSupport extends Component{
    private final Color alienColor;

    public VitalSupport(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, Color alienColor) {
        super(front, left, right, back, id);
        this.alienColor = alienColor;
    }

    @Override
    public String printComponent() {
        return " 👽" + printDirection() + " ";
    }

    @Override
    public String showComponent(){return "Vital Support! ID: " + getId();}

    public Color getAlienColor() {
        return alienColor;
    }
}
