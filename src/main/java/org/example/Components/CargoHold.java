package org.example.Components;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a cargo hold component that can store colored cargo items.
 * This component manages cargo storage with a fixed size and tracks available space.
 */
public class CargoHold extends Component{
    /** Maximum number of cargo items that can be stored */
    private final int size;
    /** Current available space for cargo items */
    private int availableSpace;
    /** List of cargo items stored in the hold */
    private List<Color> cargo;
    /** Whether this is a special cargo hold */
    private final boolean Special;

    /**
     * Constructs a new CargoHold with specified connection types, ID, special status, and size.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     * @param isSpecial whether this is a special cargo hold
     * @param size the maximum number of cargo items that can be stored
     */
    public CargoHold(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isSpecial, int size) {
        super(front, left, right, back, id);
        this.size = size;
        this.Special = isSpecial;
        this.availableSpace = size;
        this.cargo = new ArrayList<>();
    }

    /**
     * Returns whether this is a special cargo hold.
     * 
     * @return true if this is a special cargo hold, false otherwise
     */
    public boolean getSpecial() {
        return Special;
    }

    /**
     * Returns the maximum size of the cargo hold.
     * 
     * @return the maximum number of cargo items that can be stored
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the current available space in the cargo hold.
     * 
     * @return the number of available cargo slots
     */
    public int getAvailableSpace() {return availableSpace;}

    /**
     * Returns the list of cargo items currently stored.
     * 
     * @return the list of cargo colors
     */
    public List<Color> getCargo(){return cargo;}

    /**
     * Counts the number of cargo items of a specific color.
     * 
     * @param color the color to count
     * @return the number of cargo items of the specified color
     */
    public int getNumOfCargoByColor(Color color){
        int cont = 0;
        for(int i = 0; i < cargo.size(); i++)
            if(cargo.get(i).equals(color))
                cont++;
        return cont;
    }

    /**
     * Adds a cargo item of the specified color to the hold.
     * 
     * @param color the color of the cargo item to add
     */
    public void addCargo(Color color){
        cargo.add(color);
        this.availableSpace--;
    }

    /**
     * Removes a cargo item at the specified index.
     * 
     * @param index the index of the cargo item to remove
     */
    public void removeCargo(int index){
        cargo.remove(index);
        this.availableSpace++;
    }

    /**
     * Removes the first cargo item of the specified color.
     * 
     * @param color the color of the cargo item to remove
     */
    public void removeCargo(Color color){
        for (int i = 0; i < cargo.size(); i++) {
            if (cargo.get(i).equals(color)) {
                cargo.remove(i);
                this.availableSpace++;
                return;
            }
        }
    }

    /**
     * Returns the cargo item at the specified index.
     * 
     * @param index the index of the cargo item to retrieve
     * @return the color of the cargo item at the specified index
     */
    public Color getCargo(int index){
        return cargo.get(index);
    }
}
