package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class Shield extends Component{
    int dir1;
    int dir2;
    public Shield(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id) {
        super(front, left, right, back, id);
        this.dir1 = 0;
        this.dir2 = 1;
    }

    @Override
    public void shiftClockWise90(){
        ConnectionType temp = this.front;
        this.front = this.left;
        this.left = this.back;
        this.back = this.right;
        this.right = temp;

        this.dir1 = 1;
        this.dir2 = 2;
    }
    public int getDir1(){return this.dir1;}
    public int getDir2(){return this.dir2;}
}
