package org.example.Components;

import java.awt.Color;
import java.util.List;

import org.example.EnumerationType.ConnectionType;

public class CargoHold extends Component{
    private int availableSpace;
    private boolean special;
    private List<Color> cargoList;

    public CargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isSpecial, int availableSpace) {
        super(front, left, right, back, id);
        this.availableSpace = availableSpace;
        this.special = isSpecial;
    }

    // Getters:
    public boolean getSpecial() {return special;}
    public int getAvailableSpace() {return availableSpace;}
    public List<Color> getCargoList(){return cargoList;}
    public int getNumOfCargoByColor(Color color){
        int cont = 0;
        for(int i = 0; i < cargoList.size(); i++)
            if(cargoList.get(i).equals(color))
                cont++;
        return cont;
    }

    // Modifiers:
    public void addCargo(Color color){
        cargoList.add(color);
        this.availableSpace--;
    }
    public void addCargo(List<Color> cargo){
        for(Color c : cargo){
            addCargo(c);
            this.availableSpace--;
        }
    }
    public void removeCargo(Color color){
        cargoList.remove(color);
        this.availableSpace++;
    }
    public void removeCargo(List<Color> cargo){
        for(Color c : cargo){
            removeCargo(c);
            this.availableSpace++;
        }
    }
}
