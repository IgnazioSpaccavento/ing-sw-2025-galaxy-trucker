package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class NotPlaceble extends Component {

    public NotPlaceble(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String printComponent() {
        return "❌";
    }

    @Override
    public String printEnemyComponent() {
        return "❌";
    }

//    @Override
//    public String showComponent(){
//        return "#####\n#####\n#####\n";
//    }
}


