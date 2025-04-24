package org.example.EnumerationType;

public enum ConnectionType {
    FUNCTION("F"), SMOOTH("SM"), SINGLE("S"), DOUBLE("D"), UNIVERSAL("U");

    private String value;

    ConnectionType(String value) {
        this.value = value;
    }


    public boolean checkCompatibility(ConnectionType type) {
        return (this == UNIVERSAL || type == UNIVERSAL || this == type);
    }

    // Getters:
    public String getValue() {
        return value;
    }
}
