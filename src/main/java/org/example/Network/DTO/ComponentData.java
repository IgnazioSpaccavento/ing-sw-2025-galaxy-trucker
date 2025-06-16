package org.example.Network.DTO;

import java.io.Serializable;
import java.util.List;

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

    private String alienColor;
    private boolean isSpecialCargo;
    private int cargoSize;
    private List<String> cargoColors;
    private boolean isCentral;
    private int numAstronauts;
    private boolean hasPurpleAlien;
    private boolean hasBrownAlien;

    private int batteryCapacity;
    private int batteryAvailable;

    public ComponentData() {
        this.discovered = false;
    }

    public ComponentData(int id, String type, boolean discovered) {
        this.id = id;
        this.type = type;
        this.name = type;
        this.discovered = discovered;
    }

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

    public String getAlienColor() {
        return alienColor;
    }

    public void setAlienColor(String alienColor) {
        this.alienColor = alienColor;
    }

    public boolean isSpecialCargo() {
        return isSpecialCargo;
    }

    public void setSpecialCargo(boolean specialCargo) {
        isSpecialCargo = specialCargo;
    }

    public int getCargoSize() {
        return cargoSize;
    }

    public void setCargoSize(int cargoSize) {
        this.cargoSize = cargoSize;
    }

    public List<String> getCargoColors() {
        return cargoColors;
    }

    public void setCargoColors(List<String> cargoColors) {
        this.cargoColors = cargoColors;
    }

    public boolean isCentral() {
        return isCentral;
    }

    public void setCentral(boolean central) {
        isCentral = central;
    }

    public int getNumAstronauts() {
        return numAstronauts;
    }

    public void setNumAstronauts(int numAstronauts) {
        this.numAstronauts = numAstronauts;
    }

    public boolean isHasPurpleAlien() {
        return hasPurpleAlien;
    }

    public void setHasPurpleAlien(boolean hasPurpleAlien) {
        this.hasPurpleAlien = hasPurpleAlien;
    }

    public boolean isHasBrownAlien() {
        return hasBrownAlien;
    }

    public void setHasBrownAlien(boolean hasBrownAlien) {
        this.hasBrownAlien = hasBrownAlien;
    }

    public int getBatteryCapacity() {
        return batteryCapacity;
    }

    public void setBatteryCapacity(int batteryCapacity) {
        this.batteryCapacity = batteryCapacity;
    }

    public int getBatteryAvailable() {
        return batteryAvailable;
    }

    public void setBatteryAvailable(int batteryAvailable) {
        this.batteryAvailable = batteryAvailable;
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
                ", alienColor='" + alienColor + '\'' +
                ", isSpecialCargo=" + isSpecialCargo +
                ", cargoSize=" + cargoSize +
                ", cargoColors=" + cargoColors +
                ", isCentral=" + isCentral +
                ", numAstronauts=" + numAstronauts +
                ", hasPurpleAlien=" + hasPurpleAlien +
                ", hasBrownAlien=" + hasBrownAlien +
                ", batteryCapacity=" + batteryCapacity +
                ", batteryAvailable=" + batteryAvailable +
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