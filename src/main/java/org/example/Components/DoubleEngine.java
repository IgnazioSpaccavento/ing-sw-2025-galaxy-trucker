package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class DoubleEngine extends Component{
    public DoubleEngine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String printComponent() {
        return "🚂 ";
    }

    @Override
    public String printEnemyComponent() {
        return "🚂";
    }

    @Override
    public String showComponent(){
        String result = "D─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
        result += "└─" + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
        return result;
    }

    @Override
    public void shiftClockWise90(){
        throw new IllegalCallerException("Engines can't rotate!");
    }
}
