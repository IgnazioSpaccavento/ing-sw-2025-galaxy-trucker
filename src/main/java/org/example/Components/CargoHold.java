package org.example.Components;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class CargoHold extends Component{
    private final int size;
    private int availableSpace;
    private List<Color> cargo;
    private final boolean Special;

    public CargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isSpecial, int size) {
        super(front, left, right, back, id);
        this.size = size;
        this.Special = isSpecial;
        this.availableSpace = size;
        this.cargo = new ArrayList<>();
    }

    @Override
    public String printComponent() {
        return "📦 ";
    }

    @Override
    public String printEnemyComponent() {
        return "📦";
    }

    @Override
    public String showComponent(){
        String result = getNumOfCargoByColor(Color.BLUE) + "─" + getGraphicalConnectionType(front, Direction.FRONT) + "─" + getNumOfCargoByColor(Color.GREEN)+ "\n";
        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
        result += getNumOfCargoByColor(Color.YELLOW) + "─" + getGraphicalConnectionType(back, Direction.BACK) + "─" + getNumOfCargoByColor(Color.RED) +"\n";
        return result;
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
    public void addCargo(Color color){
        cargo.add(color);
        this.availableSpace--;
    }

    public void removeCargo(int index){
        cargo.remove(index);
        this.availableSpace++;
    }

    public void removeCargo(Color color){
        for (int i = 0; i < cargo.size(); i++) {
            if (cargo.get(i).equals(color)) {
                cargo.remove(i);
                this.availableSpace++;
                return;
            }
        }
    }

    public Color getCargo(int index){
        return cargo.get(index);
    }
}
