package org.example.Network.DTO.Component;

import java.awt.Color;

import org.example.Components.Component;
import org.example.Components.VitalSupport;


/**
 * Represents the data model for a vital support component.
 * This class extends the {@code ComponentData} class and holds additional
 * information related to vital support objects such as their alien color
 * and position coordinates.
 *
 * Instances of this class can be used to create functional vital support components
 * with specific properties and attributes.
 */
public class VitalSupportData extends ComponentData {
    private static final long serialVersionUID = 1L;
    private String alienColor;
    private int x;
    private int y;

    /**
     * Default constructor that initializes a new VitalSupportData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public VitalSupportData() {
        super();
    }

    /**
     * Constructor that creates a VitalSupportData instance with all properties.
     * 
     * @param id the unique identifier of the component
     * @param type the type of the component
     * @param discovered whether the component has been discovered
     * @param alienColor the color of the alien associated with this component
     * @param x the x-coordinate of the component
     * @param y the y-coordinate of the component
     */
    public VitalSupportData(int id, String type, boolean discovered, String alienColor, int x, int y) {
        super(id, type, discovered);
        this.alienColor = alienColor;
        this.x = x;
        this.y = y;
    }

    /**
     * Retrieves the x-coordinate associated with this instance of VitalSupportData.
     *
     * @return the x-coordinate as an integer.
     */
    public int getX() { return x; }
    /**
     * Sets the x-coordinate value.
     *
     * @param x the x-coordinate value to set
     */
    public void setX(int x) { this.x = x; }

    /**
     * Retrieves the Y-coordinate of the current instance.
     *
     * @return the Y-coordinate as an integer.
     */
    public int getY() { return y; }
    /**
     * Sets the y-coordinate value for the vital support data.
     *
     * @param y the y-coordinate to be assigned to this data instance
     */
    public void setY(int y) { this.y = y; }

    /**
     * Creates and returns a new instance of the VitalSupport component with the specified properties.
     * The component's attributes, such as connections and alien color, are initialized based on the
     * corresponding values retrieved from the current instance.
     *
     * @return a new VitalSupport object containing the parsed connection types, unique identifier,
     *         and alien color derived from the current instance. If the alien color is not defined,
     *         the default color will be set to Color.BLACK.
     */
    @Override
    public Component createComponent() {
        Color color = alienColor != null ? getColorFromString(alienColor) : Color.BLACK;
            
        return new VitalSupport(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            color
        );
    }

    /**
     * Sets the color of the alien associated with this object.
     * The color is stored as a string value.
     *
     * @param alienColor the color of the alien to be assigned.
     *                   This should be a valid string representation of the color.
     */
    public void setAlienColor(String alienColor) {
        this.alienColor = alienColor;
    }

    /**
     * Provides a string representation of the VitalSupportData instance.
     * The string includes details about the identifier, type, discovery status,
     * and alien color associated with the instance.
     *
     * @return a string representation of the VitalSupportData object,
     *         consisting of its id, type, discovery status, and alien color.
     */
    @Override
    public String toString() {
        return "VitalSupportData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", alienColor='" + alienColor + '\'' +
                '}';
    }
} 