package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.Empty;


/**
 * Represents an instance of component data with no additional specific properties
 * beyond what is provided by the parent class, {@link ComponentData}.
 * Primarily used to model an "empty" component within the system.
 *
 * The class provides functionality for creating an associated {@link Component}
 * object of type {@link Empty} and customizes its string representation.
 */
public class EmptyData extends ComponentData {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor that initializes a new EmptyData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public EmptyData() {
        super();
    }

    /**
     * Constructor that creates an EmptyData instance with specified properties.
     * 
     * @param id the unique identifier of the component
     * @param type the type of the component
     * @param discovered whether the component has been discovered
     */
    public EmptyData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    /**
     * Creates a new instance of the {@link Component} class of type {@link Empty},
     * initializing it with the connection types parsed from the current component data
     * and a unique identifier.
     *
     * @return a {@link Component} object of type {@link Empty} initialized with the parsed
     *         front, left, right, and back connection types as well as the unique identifier.
     */
    @Override
    public Component createComponent() {
        return new Empty(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    /**
     * Provides a string representation of the current EmptyData instance.
     * The string includes details about the identifier, type, and discovery status.
     *
     * @return a string representation of the EmptyData object, consisting of its id, type, and discovery status
     */
    @Override
    public String toString() {
        return "EmptyData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 