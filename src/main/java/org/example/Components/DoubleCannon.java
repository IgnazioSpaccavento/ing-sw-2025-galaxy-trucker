package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class DoubleCannon extends Component{
    public DoubleCannon(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);

    }

    @Override
    public String showComponent(){
        return "Double Cannon!" + showConnection();
    }
    
    @Override
    public String printComponent() {
        return "🔫🔫" + printDirection();
    }
}
