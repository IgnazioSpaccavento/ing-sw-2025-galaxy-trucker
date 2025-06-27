package org.example.EnumerationType;

/**
 * Enumeration representing different types of connections between ship components.
 * Each connection type has a specific string value and compatibility rules
 * for connecting components together.
 */
public enum ConnectionType {
    /** Function connection type - represents functional connections */
    FUNCTION("F"), 
    /** Smooth connection type - represents smooth transitions */
    SMOOTH("SM"), 
    /** Single connection type - represents single connections */
    SINGLE("S"), 
    /** Double connection type - represents double connections */
    DOUBLE("D"), 
    /** Universal connection type - represents universal connections */
    UNIVERSAL("U");

    /** The string representation of this connection type */
    private final String value;

    /**
     * Constructs a ConnectionType with the specified string value.
     * 
     * @param value the string representation of this connection type
     */
    ConnectionType(String value) {
        this.value = value;
    }

    /**
     * Checks if this connection type is compatible with another connection type.
     * Compatibility rules:
     * - UNIVERSAL is compatible with all types except SMOOTH and FUNCTION
     * - Two connection types are compatible if they are the same type (except FUNCTION)
     * 
     * @param type the connection type to check compatibility with
     * @return true if the connection types are compatible, false otherwise
     */
    public boolean checkCompatibility(ConnectionType type) {
        return ((this == UNIVERSAL && type != SMOOTH &&  type != FUNCTION) || (type == UNIVERSAL && this != SMOOTH && this != FUNCTION) || (this == type && this != FUNCTION)) ;
    }

    /**
     * Returns the string representation of this connection type.
     * 
     * @return the string value of this connection type
     */
    public String getValue() {
        return value;
    }
}
