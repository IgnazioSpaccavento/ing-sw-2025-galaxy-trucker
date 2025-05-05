package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class StructuralModules extends Component{
    public StructuralModules(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String printComponent() {
        return " ⚙️" + printDirection() + " ";
    }

    @Override
    public String showComponent(){return "Structural Module! ID: " + getId();}
}
