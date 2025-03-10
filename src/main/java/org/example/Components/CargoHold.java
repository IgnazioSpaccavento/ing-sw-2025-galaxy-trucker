package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

public class CargoHold extends Component{
    private int availableQuantity;
    private Color cargo[];

    public CargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, boolean isCentral, int availableQuantity) {
        super(front, left, right, back);
        this.availableQuantity = availableQuantity;
    }

    public void addCargo(Color color){}
    public void removeCargo(Color color){}
    public boolean checkAvailability(){
        return true;
    }
}
