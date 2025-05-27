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

    @Override
    public String showComponent(){
        String result = "┌─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
        result += "└─" + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
        return result;
    }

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
