package org.example.Network.DTO.Component;

import java.io.Serializable;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;

/**
 * DTO base per tutti i componenti - contiene solo gli attributi comuni
 */
public abstract class ComponentData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Attributi comuni a tutti i componenti
    private int id;
    private String type;
    private String name;
    private boolean discovered;
    private String frontConnection;
    private String rightConnection;
    private String backConnection;
    private String leftConnection;

    public ComponentData() {
        this.discovered = false;
    }

    public ComponentData(int id, String type, boolean discovered) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.discovered = discovered;
    }

    /**
     * Metodo astratto per creare il componente specifico
     * Ogni sottoclasse implementa la propria logica di creazione
     */
    public abstract Component createComponent();

    /**
     * Metodo di utilità per parsare le connessioni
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
     * Metodo di utilità per convertire colori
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

    // Getters e Setters per attributi comuni
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }

    public String getFrontConnection() {
        return frontConnection;
    }

    public void setFrontConnection(String frontConnection) {
        this.frontConnection = frontConnection;
    }

    public String getRightConnection() {
        return rightConnection;
    }

    public void setRightConnection(String rightConnection) {
        this.rightConnection = rightConnection;
    }

    public String getBackConnection() {
        return backConnection;
    }

    public void setBackConnection(String backConnection) {
        this.backConnection = backConnection;
    }

    public String getLeftConnection() {
        return leftConnection;
    }

    public void setLeftConnection(String leftConnection) {
        this.leftConnection = leftConnection;
    }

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ComponentData that = (ComponentData) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}