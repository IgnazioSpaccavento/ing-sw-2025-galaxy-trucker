package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

public class SpecialCargoHold extends Component{
    private final int availableQuantity;
    private Color cargo[];

    public SpecialCargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int availableQuantity, int available) {
        super(front, left, right, back);
        this.availableQuantity = availableQuantity;
    }

    public void addCargo(Color color){}
    public void removeCargo(Color color){}
    public boolean checkAvailability(){
        return true;
    }
}
