package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.DoubleCannon;

/**
 * Represents the data structure for a double cannon component.
 * This class extends the ComponentData class and provides functionality
 * specific to double cannon components, including methods to create
 * corresponding DoubleCannon objects and string representations.
 * 
 * <p>The class handles the conversion of component data into functional
 * DoubleCannon components with proper connection types and identifiers.</p>
 */
public class DoubleCannonData extends ComponentData {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor that initializes a new DoubleCannonData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public DoubleCannonData() {
        super();
    }

    /**
     * Creates and returns an instance of a DoubleCannon component. The method
     * uses the current data to determine the connection types for each
     * direction (front, left, right, and back) and the component's unique identifier.
     *
     * @return a newly created instance of {@code DoubleCannon} with configuration
     *         based on the current object's connection types and identifier.
     */
    @Override
    public Component createComponent() {
        return new DoubleCannon(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    /**
     * Returns a string representation of the DoubleCannonData object.
     * The string includes the id, type, and discovery status of the object.
     *
     * @return a string representation of the DoubleCannonData object, including its properties.
     */
    @Override
    public String toString() {
        return "DoubleCannonData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 