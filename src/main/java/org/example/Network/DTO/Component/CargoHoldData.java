package org.example.Network.DTO.Component;

import java.util.ArrayList;
import java.util.List;

import org.example.Components.CargoHold;
import org.example.Components.Component;


/**
 * Represents the data structure for a cargo hold component.
 * This class extends ComponentData and provides additional properties
 * specific to cargo holds, including special cargo status, cargo size,
 * and a list of cargo colors.
 * 
 * <p>The class manages cargo-specific attributes and provides functionality
 * to create corresponding CargoHold components with proper cargo initialization.</p>
 * 
 * <p>Cargo colors are stored as strings and converted to Color objects
 * when creating the actual component.</p>
 */
public class CargoHoldData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private boolean isSpecialCargo;
    private int cargoSize;
    private List<String> cargoColors;

    /**
     * Default constructor that initializes a new CargoHoldData instance.
     * Calls the parent class constructor and initializes cargoColors as an empty list.
     */
    public CargoHoldData() {
        super();
        this.cargoColors = new ArrayList<>();
    }

    /**
     * Creates and initializes a new CargoHold component based on the current state
     * of the CargoHoldData object. The component is configured with connection types,
     * identification, special cargo status, and size. Additionally, cargo items are
     * added to the component based on the color data provided.
     *
     * @return A new instance of CargoHold configured with the properties and cargo
     *         information from this CargoHoldData object.
     */
    @Override
    public Component createComponent() {
        CargoHold cargoHold = new CargoHold(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            isSpecialCargo,
            cargoSize > 0 ? cargoSize : 2
        );
        
        if (cargoColors != null && !cargoColors.isEmpty()) {
            for (String colorStr : cargoColors) {
                java.awt.Color cargoColor = getColorFromString(colorStr);
                cargoHold.addCargo(cargoColor);
            }
        }
        
        return cargoHold;
    }

    /**
     * Determines whether the cargo is classified as special.
     *
     * @return true if the cargo is special, false otherwise
     */
    public boolean isSpecialCargo() {
        return isSpecialCargo;
    }

    /**
     * Sets whether the cargo hold is designated for special cargo.
     *
     * @param specialCargo a boolean indicating if the cargo hold is for special cargo
     */
    public void setSpecialCargo(boolean specialCargo) {
        isSpecialCargo = specialCargo;
    }

    /**
     * Retrieves the size of the cargo.
     *
     * @return the size of the cargo as an integer
     */
    public int getCargoSize() {
        return cargoSize;
    }

    /**
     * Sets the size of the cargo hold.
     *
     * @param cargoSize the size of the cargo hold to be set
     */
    public void setCargoSize(int cargoSize) {
        this.cargoSize = cargoSize;
    }

    /**
     * Retrieves the list of cargo colors associated with the cargo hold.
     *
     * @return a list of strings representing the colors of the cargo items.
     */
    public List<String> getCargoColors() {
        return cargoColors;
    }

    /**
     * Sets the list of cargo colors for the cargo hold. If the provided list is null,
     * it initializes the cargoColors with an empty list.
     *
     * @param cargoColors the list of color names representing the cargo colors.
     *                    If null, an empty list will be assigned.
     */
    public void setCargoColors(List<String> cargoColors) {
        this.cargoColors = cargoColors != null ? cargoColors : new ArrayList<>();
    }

    /**
     * Returns a string representation of the CargoHoldData object, including its id,
     * type, discovery status, whether it contains special cargo, the size of the cargo,
     * and a list of cargo colors.
     *
     * @return a string representation of the CargoHoldData object
     */
    @Override
    public String toString() {
        return "CargoHoldData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", isSpecialCargo=" + isSpecialCargo +
                ", cargoSize=" + cargoSize +
                ", cargoColors=" + cargoColors +
                '}';
    }
} 