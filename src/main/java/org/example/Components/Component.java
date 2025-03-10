package org.example.Components;

import org.example.EnumerationType.ComponentType;
import org.example.EnumerationType.ConnectionType;

public abstract class Component {
    private ComponentType component;
    private ConnectionType front;
    private ConnectionType left;
    private ConnectionType right;
    private ConnectionType back;
    private boolean covered;

    public Component(ComponentType component, ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back){
        this.component = component;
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

    public ComponentType getComponentType(){
        return this.component;
    }

    public ConnectionType getFront(){
        return this.front;
    }
    public ConnectionType getRight(){
        return this.right;
    }
    public ConnectionType getBack(){
        return this.back;
    }
    public ConnectionType getLeft(){
        return this.left;
    }

}
