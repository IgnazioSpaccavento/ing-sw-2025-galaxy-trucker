package org.example.Components;

import java.awt.Color;
import java.util.List;

import org.example.EnumerationType.ConnectionType;

public class CargoHold extends Component{
    private int size;
    private List<Color> cargo;
    private boolean Special;

    public CargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, boolean isSpecial, int size) {
        super(front, left, right, back);
        this.size = size;
        this.Special = isSpecial;
    }

    public boolean getSpecial() {
        return Special;
    }

    public int getSize() {
        return size;
    }

    public List<Color> getCargo(){return cargo;}

    public void addCargo(Color color){
        cargo.add(color);
    }

    public void addCargo(List<Color> cargo){
        for(Color c : cargo){
            addCargo(c);
        }
    }

    public void removeCargo(Color color){
        cargo.remove(color);
    }

    public void removeCargo(List<Color> cargo){
        for(Color c : cargo){
            removeCargo(c);
        }
    }
}
