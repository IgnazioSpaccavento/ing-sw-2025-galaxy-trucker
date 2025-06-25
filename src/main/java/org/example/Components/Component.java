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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Component component = (Component) obj;
        return id == component.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
