package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ComponentType;
import org.example.EnumerationType.ConnectionType;

public class CargoHold extends Component{
    private int availableQuantity;
    private Color cargo[];

    public CargoHold(ComponentType component, ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, boolean isCentral) {
        super(component, front, left, right, back);
    }

    public void addCargo(){}
    public void removeCargo(){}
    public boolean checkAvailability(){
        return true;
    }
}
