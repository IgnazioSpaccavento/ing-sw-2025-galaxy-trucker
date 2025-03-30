package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

public class VitalSupport extends Component{
    private Color alienColor;

    public VitalSupport(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isCentral) {
        super(front, left, right, back, id);
    }
}
