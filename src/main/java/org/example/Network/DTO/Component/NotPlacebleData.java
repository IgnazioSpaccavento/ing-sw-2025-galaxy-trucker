package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.NotPlaceble;


/**
 * Represents a specific type of component data that cannot be placed
 * within the context of the application. This class serves as a specialized
 * implementation of {@link ComponentData} and provides functionality for
 * creating and representing non-placeable components.
 */
public class NotPlacebleData extends ComponentData {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor that initializes a new NotPlacebleData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public NotPlacebleData() {
        super();
    }

    /**
     * Creates an instance of the {@link Component} class of type {@link NotPlaceble},
     * initializing its connections and identifier with the parsed data from the current object.
     *
     * @return a {@link Component} object of type {@link NotPlaceble}, initialized with
     *         the front, left, right, and back connection types parsed from the
     *         component data, along with the unique identifier.
     */
    @Override
    public Component createComponent() {
        return new NotPlaceble(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    /**
     * Returns a string representation of the current NotPlacebleData instance.
     * The returned string includes details about the identifier, type, and discovery status.
     *
     * @return a string representation of the NotPlacebleData object, consisting of its id, type, and discovered status
     */
    @Override
    public String toString() {
        return "NotPlacebleData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 