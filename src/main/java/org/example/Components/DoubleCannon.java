package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class DoubleCannon extends Component{
    public DoubleCannon(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, String type) {
        super(front, left, right, back, id, type);
    }
}
