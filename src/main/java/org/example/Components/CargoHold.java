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

//    @Override
//    public String showComponent(){
//        String blue = "\u001B[34m" + getNumOfCargoByColor(Color.BLUE) + "\u001B[0m";
//        String green = "\u001B[32m" + getNumOfCargoByColor(Color.GREEN) + "\u001B[0m";
//        String yellow = "\u001B[33m" + getNumOfCargoByColor(Color.YELLOW) + "\u001B[0m";
//        String red = "\u001B[31m" + getNumOfCargoByColor(Color.RED) + "\u001B[0m";
//
//        String result = blue + "─" + getGraphicalConnectionType(front, Direction.FRONT) + "─" + green + "\n";
//        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
//        result += yellow + "─" + getGraphicalConnectionType(back, Direction.BACK) + "─" + red + "\n";
//        return result;
//    }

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
