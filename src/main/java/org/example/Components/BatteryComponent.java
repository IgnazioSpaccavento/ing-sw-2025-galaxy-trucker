package org.example.Components;

import org.example.EnumerationType.ComponentType;
import org.example.EnumerationType.ConnectionType;

public class BatteryComponent extends Component{
    private final int capacity;
    private int avialable;

    public BatteryComponent(ComponentType component, ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int capacity) {
        super(component, front, left, right, back);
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
