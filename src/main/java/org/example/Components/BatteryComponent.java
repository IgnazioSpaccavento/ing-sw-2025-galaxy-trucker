package org.example.Components;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class BatteryComponent extends Component {
    private final int capacity;
    private int available;

    public BatteryComponent(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, int capacity) {
        super(front, left, right, back, id);
        available = capacity;
        this.capacity = capacity;
    }

//    @Override
//    public String printComponent() {
//        return "🔋 ";
//    }
//
//    @Override
//    public String printEnemyComponent() {
//        return "🔋";
//    }

//    @Override
//    public String showComponent(){
//        String result = "┌─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
//        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
//        String greenCapacity = "\u001B[32m" + capacity + "\u001B[0m";
//        result += greenCapacity + "─" + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
//        return result;
//    }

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
