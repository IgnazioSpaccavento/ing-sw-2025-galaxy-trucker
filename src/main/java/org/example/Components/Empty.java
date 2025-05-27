package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class Empty extends Component {

    public Empty(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String printComponent() {
        return "";
    }

    @Override
    public String showComponent(){
        return ".....\n.....\n.....\n";
    }
}