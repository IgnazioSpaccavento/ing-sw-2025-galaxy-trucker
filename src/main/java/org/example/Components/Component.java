package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.Player;

public abstract class Component {
    private ConnectionType front;
    private ConnectionType left;
    private ConnectionType right;
    private ConnectionType back;
    private int id;
    private boolean covered;
    private String type;

    public Component(String type){
        this.type = type;
    }

    public Component(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id){
        this.front = front;
        this.left = left;
        this.right = right;
        this.back = back;
        this.id = id;
        this.covered = true;
    }

    public int getId() {
        return id;
    }


    public void shiftClockWise90(){
        ConnectionType temp = front;
        front = left;
        left = back;
        back = right;
        right = temp;
    }

    public int getComponentId(){return this.id;}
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
    public String getType(){return type;}
}