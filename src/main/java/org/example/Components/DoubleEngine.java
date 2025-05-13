package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class DoubleEngine extends Component{
    public DoubleEngine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String showComponent(){
        return "Double Engine!\n\n"  + super.showComponent();
    }

    @Override
    public String printComponent() {
        return "🚂🚂";
    }

    @Override
    public void shiftClockWise90(){
        throw new IllegalCallerException("Engines can't rotate!");
    }
}
