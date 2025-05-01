package org.example.Components;

import org.example.EnumerationType.ConnectionType;

public class BatteryComponent extends Component {
    private final int capacity;
    private int available;

    public BatteryComponent(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, int capacity) {
        super(front, left, right, back, id);
        available = capacity;
        this.capacity = capacity;
    }

    @Override
    public String showComponent(){
        return "Battery Component! ID: " + getId() ;
    }

    @Override
    public String printComponent() {
        return " 🔋" + printDirection()+ " ";
    }

    public int getAvailableSpace(){return this.capacity - this.available;}

    public int getCapacity() {return this.capacity;}

    public void setAvailable(int battery){
        available = battery;
    }

    public void addBattery(){this.available++;}
    public void addBattery(int battery){this.available += battery;}
    public void removeBattery(){available--;}
    public int getAvailability(){return available;}
}
