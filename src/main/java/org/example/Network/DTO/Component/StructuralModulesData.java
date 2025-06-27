package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.StructuralModules;


/**
 * Represents data for structural components, extending the base functionality
 * provided by the {@code ComponentData} class. This class is specifically
 * designed to manage the creation and representation of structural modules.
 *
 * The {@code StructuralModulesData} class provides specialized behavior for:
 * - Creating a {@code StructuralModules} component using connection types and an identifier.
 * - Providing a string representation including key properties such as id, type, and discovery status.
 */
public class StructuralModulesData extends ComponentData {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor that initializes a new StructuralModulesData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public StructuralModulesData() {
        super();
    }

    /**
     * Creates and returns an instance of the {@link Component} class of type {@link StructuralModules}.
     * The resulting {@link StructuralModules} object is initialized using the connection types
     * parsed from the current component data (front, left, right, and back connection strings)
     * and the unique identifier of this instance.
     *
     * @return a {@link Component} object of type {@link StructuralModules}, initialized with the parsed
     *         front, left, right, and back connection types, as well as the unique identifier.
     */
    @Override
    public Component createComponent() {
        return new StructuralModules(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    /**
     * Provides a string representation of the current StructuralModulesData instance.
     * The string includes details about the identifier, type, and discovery status.
     *
     * @return a string representation of the StructuralModulesData object, consisting of its id, type, and discovery status
     */
    @Override
    public String toString() {
        return "StructuralModulesData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 