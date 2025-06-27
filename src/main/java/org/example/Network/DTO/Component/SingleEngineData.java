package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.SingleEngine;


/**
 * The SingleEngineData class is a specialized type of ComponentData that represents
 * information and functionality specific to a single engine component in the system.
 * It provides methods to create a corresponding SingleEngine component and offers
 * a customized string representation for the instance.
 *
 * This class extends the ComponentData class and inherits its behaviors while
 * tailoring certain functionalities to address the specific needs of single engine data.
 */
public class SingleEngineData extends ComponentData {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor that initializes a new SingleEngineData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public SingleEngineData() {
        super();
    }


    /**
     * Creates a new instance of the {@link Component} class of type {@link SingleEngine},
     * initializing it with connection types parsed from the current component data
     * and the unique identifier.
     *
     * @return a {@link Component} object of type {@link SingleEngine} initialized with the
     *         parsed front, left, right, and back connection types, as well as the unique identifier.
     */
    @Override
    public Component createComponent() {
        return new SingleEngine(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    /**
     * Provides a string representation of the current SingleEngineData instance.
     * The string includes details about the identifier, type, and discovery status.
     *
     * @return a string representation of the SingleEngineData object, consisting of its id, type, and discovery status
     */
    @Override
    public String toString() {
        return "SingleEngineData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 