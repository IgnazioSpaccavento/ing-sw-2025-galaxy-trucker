package org.example.Network.DTO;

import org.example.Components.Component;

import java.io.Serializable;

public class ComponentData implements Serializable {
    private static final long serialVersionUID = 1L;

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
        this.name = type;
        this.discovered = discovered;
    }

    // Getters and Setters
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