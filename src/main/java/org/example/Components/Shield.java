package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class Shield extends Component{
    int dir1;
    int dir2;
    public Shield(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
        this.dir1 = 0;
        this.dir2 = 1;
    }

    @Override
    public String printComponent() {
        return "🛡️";
    }

    @Override
    public String printEnemyComponent() {
        return "🛡️";
    }

//    @Override
//    public String showComponent(){
//        String topLeft = "┌";
//        String topRight = "┐";
//        String bottomLeft = "└";
//        String bottomRight = "┘";
//        String greenX = "\u001B[32mX\u001B[0m";
//
//        if (dir1 == 0 && dir2 == 1) {
//            topRight = greenX;
//        } else if (dir1 == 1 && dir2 == 2) {
//            bottomRight = greenX;
//        } else if (dir1 == 2 && dir2 == 3) {
//            bottomLeft = greenX;
//        } else if (dir1 == 3 && dir2 == 0) {
//            topLeft = greenX;
//        }
//
//        String result = topLeft + "─" + getGraphicalConnectionType(front, Direction.FRONT) + "─" + topRight + "\n";
//        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
//        result += bottomLeft + "─" + getGraphicalConnectionType(back, Direction.BACK) + "─" + bottomRight + "\n";
//        return result;
//    }

    @Override
    public void shiftClockWise90(){
        ConnectionType temp = this.front;
        this.front = this.left;
        this.left = this.back;
        this.back = this.right;
        this.right = temp;

        this.dir1 = (this.dir1 + 1) % 4;
        this.dir2 = (this.dir2 + 1) % 4;

        rotated = (rotated + 1) % 4;
    }

    public int getDir1() {return this.dir1;}

    public int getDir2() {return this.dir2;}

}
