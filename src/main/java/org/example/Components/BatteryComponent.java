package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class BatteryComponent extends Component{
    private final int capacity;
    private int available;

    public BatteryComponent(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int capacity) {
        super(front, left, right, back);
        available = 0;
        this.capacity = capacity;
    }

    public void setAvailable(int battery){
        available = battery;
    }

    public int getAvailable(){
        return available;
    }

    public boolean checkAvailability(){
        return true;
    }

    public int getAvailability(){return available;}
}
