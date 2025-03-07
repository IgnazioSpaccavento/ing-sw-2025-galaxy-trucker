package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class BatteryComponent extends Component{
    private final int capacity;
    private int avialable;

    public BatteryComponent(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int capacity) {
        super(front, left, right, back);
        avialable = 0;
        this.capacity = capacity;
    }

    public void editBattery(int battery){
        avialable += battery;
    }

    public boolean checkAvailability(){
        return true;
    }
}
