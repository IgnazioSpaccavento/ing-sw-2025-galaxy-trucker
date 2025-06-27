package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.SingleCannon;

/**
 * Represents the data structure for a single cannon component.
 * This class extends the ComponentData class and provides functionality
 * specific to single cannon components, including methods to create
 * corresponding SingleCannon objects and string representations.
 * 
 * <p>The class handles the conversion of component data into functional
 * SingleCannon components with proper connection types and identifiers.</p>
 */
public class SingleCannonData extends ComponentData {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor that initializes a new SingleCannonData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public SingleCannonData() {
        super();
    }

    /**
     * Constructor that creates a SingleCannonData instance with specified properties.
     * 
     * @param id the unique identifier of the component
     * @param type the type of the component
     * @param discovered whether the component has been discovered
     */
    public SingleCannonData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    /**
     * Creates a new instance of the {@link Component} class of type {@link SingleCannon}.
     * The instance is initialized with connection types parsed from the front, left, right, and back connections,
     * as well as a unique identifier.
     *
     * @return a {@link SingleCannon} object initialized with the parsed connection types and the unique identifier.
     */
    @Override
    public Component createComponent() {
        return new SingleCannon(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    /**
     * Provides a string representation of the current SingleCannonData instance.
     * The representation includes details about the identifier, type, and discovery status.
     *
     * @return a string representation of the SingleCannonData object, consisting of its id, type, and discovery status
     */
    @Override
    public String toString() {
        return "SingleCannonData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 