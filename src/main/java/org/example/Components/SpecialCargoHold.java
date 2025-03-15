package org.example.Components;

import java.awt.Color;
import java.util.*;

import org.example.EnumerationType.ConnectionType;

public class SpecialCargoHold extends Component{
    private int availableQuantity;
    private List<Color> cargo;

    public SpecialCargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int availableQuantity, int available) {
        super(front, left, right, back);
        this.availableQuantity = availableQuantity;
    }

    public int getAvaiableQuantity(){
        return availableQuantity;
    }

    public void addCargo(Color c){
        cargo.add(c);
    }

    public List<Color>  getCargo(){return cargo;}


    public void addCargo(List<Color> cargo){
        for(Color c : cargo){
            addCargo(c);
        }
    }

    public void removeCargo(Color c){
        cargo.remove(c);
    }

    public void removeCargo(List<Color> cargo){
        for(Color c : cargo){
            removeCargo(c);
        }
    }
}
