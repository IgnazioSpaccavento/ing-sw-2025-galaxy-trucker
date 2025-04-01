package org.example.Components;

import java.awt.Color;
import java.util.List;

import org.example.EnumerationType.ConnectionType;

public class CargoHold extends Component{
    private int size;
    private int availableSpace;
    private List<Color> cargo;
    private boolean Special;

    public CargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isSpecial, int size) {
        super(front, left, right, back, id);
        this.size = size;
        this.Special = isSpecial;
    }

    public boolean getSpecial() {
        return Special;
    }

    public int getSize() {
        return size;
    }

    public int getAvailableSpace() {return availableSpace;}

    public List<Color> getCargo(){return cargo;}

    public int getNumOfCargoByColor(Color color){
        int cont = 0;
        for(int i = 0; i < cargo.size(); i++)
            if(cargo.get(i).equals(color))
                cont++;
        return cont;
    }

    // Modifiers:
    public void addCargo(int index, Color color){
        cargo.add(index, color);
        this.availableSpace--;
    }

    public void removeCargo(int index){
        cargo.remove(index);
        this.availableSpace++;
    }

    public Color getCargo(int index){
        return cargo.get(index);
    }

    /**
     *
     * @return The list of goods  in the cargo hold
     */
    public List<Color> getCargoList() {
        return cargo;
    }
}
