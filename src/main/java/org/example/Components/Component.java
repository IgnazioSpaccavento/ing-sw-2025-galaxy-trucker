package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.Player;

public abstract class Component {
    private ConnectionType front;
    private ConnectionType left;
    private ConnectionType right;
    private ConnectionType back;
    private boolean covered;

    public Component() {}

    public Component(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back){
        this.front = front;
        this.left = left;
        this.right = right;
        this.back = back;
        this.covered = true;
    }
    public void shiftClockWise90(){}

    public void discoverComponent(){
        if(covered)
            covered = false;
    }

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
}