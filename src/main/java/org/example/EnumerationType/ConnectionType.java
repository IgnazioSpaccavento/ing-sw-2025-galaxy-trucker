package org.example.EnumerationType;

public enum ConnectionType {
    FUNCTION("F"), SMOOTH("SM"), SINGLE("S"), DOUBLE("D"), UNIVERSAL("U");

    private String value;

    // Constructor:
    private ConnectionType(String value) {
        this.value = value;
    }

    // Getters:
    public String getValue() {
        return value;
    }

    public int getLinkages() {
        return 1;
    }
}



