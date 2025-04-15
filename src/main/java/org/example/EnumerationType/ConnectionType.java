package org.example.EnumerationType;

public enum ConnectionType {
    FUNCTION("F"), SMOOTH("SM"), SINGLE("S"), DOUBLE("D"), UNIVERSAL("U");

    private String value;

    ConnectionType(String value) {
        this.value = value;
    }

    public static ConnectionType fromString(String value) {
        for (ConnectionType type : ConnectionType.values())
            if (type.getValue().equals(value))
                return type;

        throw new IllegalArgumentException("Not valid!");
    }

    public boolean checkCompatibility(ConnectionType type) {
        return this == UNIVERSAL || type == UNIVERSAL || this == type;
    }

    // Getters:
    public String getValue() {
        return value;
    }

    public int getLinkages() {
        return 1;
    }
}
