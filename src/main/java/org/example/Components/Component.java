package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public abstract class Component {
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

    public abstract String showComponent();

    protected String showConnection(){
        return "FRONT: " + front + "\nLEFT: " + left + "\nRIGHT: " + right + "\nBACK: " + back;
    }

    public void shiftClockWise90(){
        ConnectionType temp = front;
        front = left;
        left = back;
        back = right;
        right = temp;
        rotated = (rotated + 1) % 4;
    }
    public void discoverComponent(){
        if(covered)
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
            default -> front;
        };
    }

    public abstract String printComponent();

    public String printDirection(){
        return switch (rotated) {
            case 0 -> "↑ ";
            case 1 -> "→ ";
            case 2 -> "↓ ";
            case 3 -> "← ";
            default -> "  ";
        };
    }
}