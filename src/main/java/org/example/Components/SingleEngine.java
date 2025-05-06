package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class SingleEngine extends Component{
    public SingleEngine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String printComponent() {
        return " 🚂" + printDirection() + " ";
    }

    @Override
    public String showComponent(){return "Single Engine!\n" + showConnection();}

    @Override
    public void shiftClockWise90(){
        throw new IllegalCallerException("Engines can't rotate!");
    }
}
