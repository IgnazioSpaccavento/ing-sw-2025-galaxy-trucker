package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.DoubleEngine;


/**
 * The DoubleEngineData class represents a specific type of component data for a double engine.
 * It extends the ComponentData class, inheriting its properties and methods while providing
 * additional functionality specific to the double engine component.
 *
 * This class includes methods to:
 * - Create a new instance of the DoubleEngine component with its connections and identifier.
 * - Provide a string representation of the DoubleEngineData object.
 */
public class DoubleEngineData extends ComponentData {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor that initializes a new DoubleEngineData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public DoubleEngineData() {
        super();
    }

    /**
     * Instantiates a new DoubleEngine component using parsed connection types and the component ID.
     * The method retrieves the connection types for all directions (front, left, right, back) from
     * the corresponding methods, parses them into ConnectionType objects, and creates a new
     * DoubleEngine instance with these connection types and the unique component ID.
     *
     * @return a newly created DoubleEngine object initialized with parsed connection types and ID
     */
    @Override
    public Component createComponent() {
        return new DoubleEngine(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    /**
     * Returns a string representation of the DoubleEngineData object.
     * The string includes the id, type, and discovery status.
     *
     * @return A string representation of the DoubleEngineData object, including its properties.
     */
    @Override
    public String toString() {
        return "DoubleEngineData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 