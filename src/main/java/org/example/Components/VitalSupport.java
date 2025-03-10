package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ComponentType;
import org.example.EnumerationType.ConnectionType;

public class VitalSupport extends Component{
    private Color alienColor;

    public VitalSupport(ComponentType component, ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, boolean isCentral) {
        super(component, front, left, right, back);
    }
}
