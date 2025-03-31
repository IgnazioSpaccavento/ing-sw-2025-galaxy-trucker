package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class Shield extends Component{
    Direction dir1;
    Direction dir2;
    public Shield(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
        dir1 = Direction.FRONT;
        dir2 = Direction.RIGHT;
    }

    public Direction getDir1() {return dir1;}

    public Direction getDir2() {return dir2;}

}
