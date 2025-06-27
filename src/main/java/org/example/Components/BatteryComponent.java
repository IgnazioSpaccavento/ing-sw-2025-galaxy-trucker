package org.example.Components;

import org.example.EnumerationType.ConnectionType;

/**
 * Represents a battery component that can store and manage energy.
 * This component has a maximum capacity and tracks available energy.
 */
public class BatteryComponent extends Component {
    /** Maximum energy capacity of the battery */
    private final int capacity;
    /** Current available energy in the battery */
    private int available;

    /**
     * Constructs a new BatteryComponent with specified connection types, ID, and capacity.
     * 
     * @param front the connection type on the front side
     * @param left the connection type on the left side
     * @param right the connection type on the right side
     * @param back the connection type on the back side
     * @param id the unique identifier for this component
     * @param capacity the maximum energy capacity of the battery
     */
    public BatteryComponent(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, int capacity) {
        super(front, left, right, back, id);
        available = capacity;
        this.capacity = capacity;
    }

    /**
     * Returns the amount of used space in the battery.
     * 
     * @return the number of energy units currently stored
     */
    public int getAvailableSpace(){return this.capacity - this.available;}
    
    /**
     * Returns the maximum capacity of the battery.
     * 
     * @return the battery capacity
     */
    public int getCapacity() {return this.capacity;}
    
    /**
     * Sets the available energy to a specific value.
     * 
     * @param battery the new amount of available energy
     */
    public void setAvailable(int battery){
        available = battery;
    }
    
    /**
     * Adds one unit of energy to the battery.
     */
    public void addBattery(){this.available++;}
    
    /**
     * Adds a specified amount of energy to the battery.
     * 
     * @param battery the amount of energy to add
     */
    public void addBattery(int battery){this.available += battery;}
    
    /**
     * Removes one unit of energy from the battery.
     */
    public void removeBattery(){available--;}
    
    /**
     * Returns the current amount of available energy.
     * 
     * @return the available energy units
     */
    public int getAvailability(){return available;}
}
