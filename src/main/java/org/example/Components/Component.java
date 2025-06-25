package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import java.io.Serializable;

public abstract class Component implements Serializable {
    protected ConnectionType front;
    protected ConnectionType left;
    protected ConnectionType right;
    protected ConnectionType back;
    protected int rotated;
    private int id;
    private boolean covered;

    public Component(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id){
        this.front = front;
        this.left = left;
        this.right = right;
        this.back = back;
        this.id = id;
        this.covered = true;
        rotated = 0;
    }

//    public abstract String printEnemyComponent();

//    public String showComponent(){
//        String result = "┌─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
//        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
//        result += "└─" + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
//        return result;
//    }

    public void shiftClockWise90(){
        ConnectionType temp = front;
        front = left;
        left = back;
        back = right;
        right = temp;
        rotated = (rotated + 1) % 4;
    }
    public void discoverComponent() {
        covered = false;
    }

    public boolean getCovered() {return this.covered;}
    public int getId() {return id;}
    public ConnectionType getFront() {
        return front;
    }
    public ConnectionType getLeft() {
        return left;
    }
    public ConnectionType getRight() {
        return right;
    }
    public ConnectionType getBack() {
        return back;
    }
    public ConnectionType getConnectionType(Direction direction) {
        return switch (direction) {
            case LEFT -> left;
            case RIGHT -> right;
            case BACK -> back;
            default -> front; // This default case should ideally cover 'FRONT' explicitly
        };
    }

//    public abstract String printComponent();

//    public String printDirection(){
//        return switch (rotated) {
//            case 0 -> "↑";
//            case 1 -> "→";
//            case 2 -> "↓";
//            case 3 -> "←";
//            default -> "  ";
//        };
//    }

//    public String getGraphicalConnectionType(ConnectionType type, Direction direction) {
//        if (type == null) return " ";
//
//        if (direction == Direction.FRONT) {
//            return switch (type) {
//                case UNIVERSAL -> "3";
//                case DOUBLE -> "2";
//                case SINGLE -> "1";
//                case FUNCTION -> "↑";
//                case SMOOTH -> "─";
//            };
//        } else if (direction == Direction.BACK) {
//            return switch (type) {
//                case UNIVERSAL -> "3";
//                case DOUBLE -> "2";
//                case SINGLE -> "1";
//                case FUNCTION -> "↓";
//                case SMOOTH -> "─";
//            };
//        } else if (direction == Direction.LEFT) {
//            return switch (type) {
//                case UNIVERSAL -> "3";
//                case DOUBLE -> "2";
//                case SINGLE -> "1";
//                case FUNCTION -> "←";
//                case SMOOTH -> "│";
//            };
//        } else { // RIGHT
//            return switch (type) {
//                case UNIVERSAL -> "3";
//                case DOUBLE -> "2";
//                case SINGLE -> "1";
//                case FUNCTION -> "→";
//                case SMOOTH -> "│";
//            };
//        }
//    }
}
