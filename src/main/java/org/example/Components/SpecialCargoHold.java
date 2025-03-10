package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ComponentType;
import org.example.EnumerationType.ConnectionType;

public class SpecialCargoHold extends Component{
    private final int capacity;
    private int available;
    private Color cargo[];

    public SpecialCargoHold(ComponentType component, ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int capacity, int available) {
        super(component, front, left, right, back);
        this.capacity = capacity;
        this.available = 0;
    }

    public void addCargo(){}
    public void removeCargo(){}
    public boolean checkAvailability(){
        return true;
    }
}
