package org.example.Network.DTO.Component;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;


/**
 * Represents data specific to a battery component within the system.
 * Contains information about battery capacity and current availability,
 * and provides functionality to create a specific battery component
 * using the data.
 * 
 * <p>The class manages battery-specific attributes including capacity
 * and current availability levels, with proper validation and default
 * values for robust component creation.</p>
 */
public class    BatteryComponentData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private int batteryCapacity;
    private int batteryAvailable;

    /**
     * Default constructor that initializes a new BatteryComponentData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public BatteryComponentData() {
        super();
    }

    /**
     * Creates and initializes a BatteryComponent instance using the current state
     * of the BatteryComponentData object. The method constructs the BatteryComponent
     * with the connection types, ID, battery capacity, and battery availability.
     *
     * @return a fully initialized BatteryComponent instance.
     */
    @Override
    public Component createComponent() {
        BatteryComponent battery = new BatteryComponent(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            batteryCapacity > 0 ? batteryCapacity : 3
        );
        
        if (batteryAvailable >= 0) {
            battery.setAvailable(batteryAvailable);
        }
        
        return battery;
    }

    /**
     * Sets the battery capacity for this battery component data.
     *
     * @param batteryCapacity the capacity of the battery to set, measured as an integer value
     */
    public void setBatteryCapacity(int batteryCapacity) {
        this.batteryCapacity = batteryCapacity;
    }

    /**
     * Retrieves the battery capacity as an integer value.
     *
     * @return the battery capacity.
     */
    public int getBatteryCapacity() {
        return batteryCapacity;
    }

    /**
     * Retrieves the remaining available battery capacity as an integer value.
     *
     * @return the battery capacity currently available.
     */
    public int getBatteryAvailable() {
        return batteryAvailable;
    }

    /**
     * Sets the available battery level.
     *
     * @param batteryAvailable the amount of available battery to set.
     *                          It must be a non-negative integer.
     */
    public void setBatteryAvailable(int batteryAvailable) {
        this.batteryAvailable = batteryAvailable;
    }

    /**
     * Provides a string representation of the BatteryComponentData object.
     *
     * @return a string that contains the field values of the BatteryComponentData object.
     */
    @Override
    public String toString() {
        return "BatteryComponentData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", batteryCapacity=" + batteryCapacity +
                ", batteryAvailable=" + batteryAvailable +
                '}';
    }
} 