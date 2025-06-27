package org.example.Network.DTO.Component;

import java.io.Serializable;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;


/**
 * Abstract base class for component data structures used in network communication.
 * This class provides the foundation for all component data objects, containing
 * common properties such as identification, type, name, discovery status, and
 * connection information for all four directions.
 * 
 * <p>The class implements Serializable to allow objects to be transmitted over
 * the network and provides utility methods for parsing connection types and
 * converting color strings to Color objects.</p>
 * 
 * <p>Subclasses of ComponentData should implement the abstract createComponent()
 * method to provide specific component creation logic based on their data.</p>
 * 
 * <p>The class also provides proper equals() and hashCode() implementations
 * based on the component's unique identifier.</p>
 */
public abstract class ComponentData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    
    private int id;
    private String type;
    private String name;
    private boolean discovered;
    private String frontConnection;
    private String rightConnection;
    private String backConnection;
    private String leftConnection;

    /**
     * Default constructor that initializes a new ComponentData instance.
     * Sets the discovered status to false by default.
     */
    public ComponentData() {
        this.discovered = false;
    }

    /**
     * Constructor that creates a ComponentData instance with specified properties.
     * 
     * @param id the unique identifier of the component
     * @param type the type of the component
     * @param discovered whether the component has been discovered
     */
    public ComponentData(int id, String type, boolean discovered) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.discovered = discovered;
    }

    /**
     * Creates and returns an instance of a Component based on the specific details
     * defined in the implementing class.
     *
     * @return a new instance of a Component initialized with the appropriate data
     */
    public abstract Component createComponent();

    /**
     * Parses the provided connection string and converts it to a corresponding {@link ConnectionType}.
     * If the input string is null or does not match any valid {@link ConnectionType}, the default value {@code ConnectionType.SMOOTH} is returned.
     *
     * @param connectionStr the string representation of the connection type to be parsed. Can be null.
     * @return the {@link ConnectionType} corresponding to the input string, or {@code ConnectionType.SMOOTH} if the input is null or invalid.
     */
    protected ConnectionType parseConnectionType(String connectionStr) {
        if (connectionStr == null) return ConnectionType.SMOOTH;
        
        try {
            return ConnectionType.valueOf(connectionStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ConnectionType.SMOOTH;
        }
    }

    /**
     * Converts a given string representation of a color to its corresponding java.awt.Color object.
     * If the input string is null or doesn't match a known color, the method returns Color.BLACK.
     *
     * @param colorStr the string representation of the color (case-insensitive).
     *                 Supported color names: "red", "blue", "green", "yellow", "black",
     *                 "white", "orange", "pink", "purple", "cyan", "magenta".
     * @return the java.awt.Color corresponding to the input string, or Color.BLACK if the input is
     *         null or unrecognized.
     */
    protected java.awt.Color getColorFromString(String colorStr) {
        if (colorStr == null) return java.awt.Color.BLACK;

        return switch (colorStr.toLowerCase()) {
            case "red" -> java.awt.Color.RED;
            case "blue" -> java.awt.Color.BLUE;
            case "green" -> java.awt.Color.GREEN;
            case "yellow" -> java.awt.Color.YELLOW;
            case "black" -> java.awt.Color.BLACK;
            case "white" -> java.awt.Color.WHITE;
            case "orange" -> java.awt.Color.ORANGE;
            case "pink", "purple" -> java.awt.Color.PINK;
            case "cyan" -> java.awt.Color.CYAN;
            case "magenta" -> java.awt.Color.MAGENTA;
            default -> java.awt.Color.BLACK;
        };
    }

    
    /**
     * Retrieves the unique identifier associated with this instance.
     *
     * @return the unique identifier as an integer
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for the component.
     *
     * @param id the unique identifier to set for the component
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retrieves the type of the component.
     *
     * @return a string representing the type of the component.
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the type of the component data.
     *
     * @param type the type of the component as a string
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Retrieves the name of the component.
     *
     * @return the name of the component as a String.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name property of the component data.
     *
     * @param name the name to be assigned to the component
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Determines whether the component has been discovered.
     *
     * @return true if the component is marked as discovered, false otherwise
     */
    public boolean isDiscovered() {
        return discovered;
    }

    /**
     * Sets the discovered status of the component.
     *
     * @param discovered a boolean value indicating whether the component has been discovered (true) or not (false)
     */
    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }

    /**
     * Retrieves the front connection type associated with this component data.
     *
     * @return a string representing the front connection type.
     */
    public String getFrontConnection() {
        return frontConnection;
    }

    /**
     * Sets the value of the front connection for the component.
     *
     * @param frontConnection a string specifying the front connection type
     */
    public void setFrontConnection(String frontConnection) {
        this.frontConnection = frontConnection;
    }

    /**
     * Retrieves the value of the rightConnection.
     *
     * @return the current value of rightConnection as a String
     */
    public String getRightConnection() {
        return rightConnection;
    }

    /**
     * Sets the right connection for the component.
     *
     * @param rightConnection the string representation of the right connection
     */
    public void setRightConnection(String rightConnection) {
        this.rightConnection = rightConnection;
    }

    /**
     * Retrieves the connection string for the "back" direction of the component.
     *
     * @return a string representing the back connection, or null if no connection is set.
     */
    public String getBackConnection() {
        return backConnection;
    }

    /**
     * Sets the back connection for this component.
     *
     * @param backConnection the back connection string to set
     */
    public void setBackConnection(String backConnection) {
        this.backConnection = backConnection;
    }

    /**
     * Retrieves the left connection of the component.
     *
     * @return the left connection as a String
     */
    public String getLeftConnection() {
        return leftConnection;
    }

    /**
     * Sets the left connection of the component.
     *
     * @param leftConnection the string representing the left connection of the component
     */
    public void setLeftConnection(String leftConnection) {
        this.leftConnection = leftConnection;
    }

    /**
     * Returns a string representation of the ComponentData object.
     * The string includes the id, type, name, discovered status,
     * and the connections (front, right, back, and left).
     *
     * @return a string representation of the ComponentData object
     */
    @Override
    public String toString() {
        return "ComponentData{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", name='" + name + '\'' +
                ", discovered=" + discovered +
                ", connections=[" + frontConnection + "," + rightConnection +
                "," + backConnection + "," + leftConnection + "]" +
                '}';
    }

    /**
     * Compares this object to the specified object for equality.
     *
     * @param o the reference object with which to compare
     * @return true if this object is the same as the specified object; false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ComponentData that = (ComponentData) o;
        return id == that.id;
    }

    /**
     * Computes the hash code for this object based on its unique identifier.
     *
     * @return the hash code value of this object.
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}