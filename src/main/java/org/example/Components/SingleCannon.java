package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class SingleCannon extends Component{
    public SingleCannon(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String showComponent(){
        return "Single Cannon!" + showConnection();
    }
    
    @Override
    public String printComponent() {
        return " 🔫" + printDirection() + " ";
    }
}
