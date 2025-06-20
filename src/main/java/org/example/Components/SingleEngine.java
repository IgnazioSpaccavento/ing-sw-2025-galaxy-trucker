package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class SingleEngine extends Component{
    public SingleEngine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
    }

//    @Override
//    public String printComponent() {
//        return "🚂";
//    }
//
//    @Override
//    public String printEnemyComponent() {
//        return "🚂";
//    }

    @Override
    public void shiftClockWise90(){
        throw new IllegalCallerException("Engines can't rotate!");
    }

//    @Override
//    public String showComponent(){
//        String frontStr = getGraphicalConnectionType(front, org.example.EnumerationType.Direction.FRONT);
//        frontStr = frontStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
//        String result = " ─" + frontStr + "─┐\n";
//        String leftStr = getGraphicalConnectionType(left, org.example.EnumerationType.Direction.LEFT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
//        String rightStr = getGraphicalConnectionType(right, org.example.EnumerationType.Direction.RIGHT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
//        result += leftStr + printComponent() + rightStr + "\n";
//        String backStr = getGraphicalConnectionType(back, org.example.EnumerationType.Direction.BACK);
//        backStr = backStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
//        result += "└─" + backStr + "─┘\n";
//        return result;
//    }
}
