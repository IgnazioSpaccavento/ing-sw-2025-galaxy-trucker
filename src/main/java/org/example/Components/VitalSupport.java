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
        return "  👽  ";
    }

    @Override
    public String showComponent(){
        return "Vital Support!\n\n"  + super.showComponent();
    }

    public Color getAlienColor() {
        return alienColor;
    }
}
