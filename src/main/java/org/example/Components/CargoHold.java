package org.example.Components;

import java.awt.Color;
import java.util.List;

import org.example.EnumerationType.ConnectionType;

public class CargoHold extends Component{
    private int size;
    private List<Color> cargo;
    private boolean Special;

    public CargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, String type, boolean isSpecial, int size) {
        super(front, left, right, back, id, type);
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

    public int getNumOfCargoByColor(Color color){
        int cont = 0;
        for(int i = 0; i < cargo.size(); i++)
            if(cargo.get(i).equals(color))
                cont++;
        return cont;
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
