package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class DoubleEngine extends Component{
    public DoubleEngine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

    @Override
    public String printComponent() {
        return "🚂";
    }

    @Override
    public String printEnemyComponent() {
        return "🚂";
    }

//    @Override
//    public String showComponent(){
//        String redD = "\u001B[31mD\u001B[0m";
//        String frontStr = getGraphicalConnectionType(front, Direction.FRONT);
//        frontStr = frontStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
//        String result = redD + "─" + frontStr + "─┐\n";
//        String leftStr = getGraphicalConnectionType(left, Direction.LEFT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
//        String rightStr = getGraphicalConnectionType(right, Direction.RIGHT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
//        result += leftStr + printComponent() + rightStr + "\n";
//        String backStr = getGraphicalConnectionType(back, Direction.BACK);
//        backStr = backStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
//        result += "└─" + backStr + "─┘\n";
//        return result;
//    }

    @Override
    public void shiftClockWise90(){
        throw new IllegalCallerException("Engines can't rotate!");
    }
}
