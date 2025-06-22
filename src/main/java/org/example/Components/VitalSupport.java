package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

public class VitalSupport extends Component{
    private final Color alienColor;

    public VitalSupport(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, Color alienColor) {
        super(front, left, right, back, id);
        this.alienColor = alienColor;
    }

//    @Override
//    public String printComponent() {
//        return "👽 ";
//    }
//
//    @Override
//    public String printEnemyComponent() {
//        return "👽";
//    }

//    @Override
//    public String showComponent(){
//        String result = "┌─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
//        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
//        result += getEmojiColor() + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
//        return result;
//    }

//    private String getEmojiColor() {
//        if (alienColor == Color.BLACK) {
//            return "🟤";
//        }
//        return "🟣";
//    }

    public Color getAlienColor() {
        return alienColor;
    }
    public String getAlienColorString(){
        return alienColor == Color.BLACK ? "Black" : "Pink";
    }
}
