package org.example.Network.DTO;

import java.awt.Color;
import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.example.Network.DTO.Component.ComponentData;

public class PlayerShipData implements Serializable {
    private static final long serialVersionUID = 1L;

    private String playerNickname;
    private String playerColor;
    private Color color;
    private int credit;
    private int numAstronaut;
    private ComponentData tookComponent;
    private List<ComponentData> bookedComponents;
    private ComponentData[][] shipGrid;
    private boolean isReady;
    private int position;

    private int exposedConnectors;
    private List<String> cargoList;
    private List<Color> cargo;
    private List<ComponentData> lostComponents;
    private int bookableComponentsLeft;
    private boolean hasTookComponent;
    private List<Point> incorrectComponentPositions;

    public PlayerShipData() {
        this.bookedComponents = new ArrayList<>();
        this.shipGrid = new ComponentData[12][12];
        this.isReady = false;
        this.position = -1;
        this.cargoList = new ArrayList<>();
        this.cargo = new ArrayList<>();
        this.lostComponents = new ArrayList<>();
        this.exposedConnectors = 0;
        this.bookableComponentsLeft = 2;
        this.hasTookComponent = false;
        this.incorrectComponentPositions = new ArrayList<>();
    }

    public String getPlayerNickname() {
        return playerNickname;
    }

    public void setPlayerNickname(String playerNickname) {
        this.playerNickname = playerNickname;
    }

    public String getPlayerColor() {
        return playerColor;
    }

    public void setPlayerColor(String playerColor) {
        this.playerColor = playerColor;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public int getCredit() {
        return credit;
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }

    public int getNumAstronaut() {
        return numAstronaut;
    }

    public void setNumAstronaut(int numAstronaut) {
        this.numAstronaut = numAstronaut;
    }

    public ComponentData getTookComponent() {
        return tookComponent;
    }

    public void setTookComponent(ComponentData tookComponent) {
        this.tookComponent = tookComponent;
    }

    public List<ComponentData> getBookedComponents() {
        return bookedComponents;
    }

    public void setBookedComponents(List<ComponentData> bookedComponents) {
        this.bookedComponents = bookedComponents != null ? bookedComponents : new ArrayList<>();
    }

    public ComponentData[][] getShipGrid() {
        return shipGrid;
    }

    public void setShipGrid(ComponentData[][] shipGrid) {
        this.shipGrid = shipGrid;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean ready) {
        isReady = ready;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getExposedConnectors() {
        return exposedConnectors;
    }

    public void setExposedConnectors(int exposedConnectors) {
        this.exposedConnectors = exposedConnectors;
    }

    public List<String> getCargoList() {
        return cargoList;
    }

    public void setCargoList(List<String> cargoList) {
        this.cargoList = cargoList != null ? cargoList : new ArrayList<>();
    }

    public List<Color> getCargo() {
        return cargo;
    }

    public void setCargo(List<Color> cargo) {
        this.cargo = cargo != null ? cargo : new ArrayList<>();
    }

    public List<ComponentData> getLostComponents() {
        return lostComponents;
    }

    public void setLostComponents(List<ComponentData> lostComponents) {
        this.lostComponents = lostComponents != null ? lostComponents : new ArrayList<>();
    }

    public int getBookableComponentsLeft() {
        return bookableComponentsLeft;
    }

    public void setBookableComponentsLeft(int bookableComponentsLeft) {
        this.bookableComponentsLeft = bookableComponentsLeft;
    }

    public boolean isHasTookComponent() {
        return tookComponent != null;
    }

    public void setHasTookComponent(boolean hasTookComponent) {
        this.hasTookComponent = hasTookComponent;
    }

    public void addBookedComponent(ComponentData component) {
        if (bookedComponents == null) {
            bookedComponents = new ArrayList<>();
        }
        if (!bookedComponents.contains(component)) {
            bookedComponents.add(component);
        }
    }

    public void removeBookedComponent(int componentId) {
        if (bookedComponents != null) {
            bookedComponents.removeIf(comp -> comp.getId() == componentId);
        }
    }

    public boolean hasBookedComponent(int componentId) {
        return bookedComponents != null && bookedComponents.contains(componentId);
    }

    public int getBookedComponentsCount() {
        return bookedComponents != null ? bookedComponents.size() : 0;
    }

    public boolean hasTookComponent() {
        return tookComponent != null || hasTookComponent;
    }

    public void clearTookComponent() {
        tookComponent = null;
    }

    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < shipGrid.length && y >= 0 && y < shipGrid[0].length;
    }

    public ComponentData getComponentAt(int x, int y) {
        if (isValidPosition(x, y)) {
            return shipGrid[x][y];
        }
        return null;
    }

    public void setComponentAt(int x, int y, ComponentData component) {
        if (isValidPosition(x, y)) {
            shipGrid[x][y] = component;
        }
    }

    public List<Point> getIncorrectComponentPositions() {
        return incorrectComponentPositions;
    }

    public void setIncorrectComponentPositions(List<Point> incorrectComponentPositions) {
        this.incorrectComponentPositions = incorrectComponentPositions != null ? incorrectComponentPositions : new ArrayList<>();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlayerShipData)) return false;

        PlayerShipData other = (PlayerShipData) obj;
        return Objects.equals(playerNickname, other.playerNickname) &&
                Objects.equals(tookComponent, other.tookComponent) &&
                Objects.equals(bookedComponents, other.bookedComponents) &&
                Arrays.deepEquals(shipGrid, other.shipGrid);
    }

    @Override
    public String toString() {
        return "PlayerShipData{" +
                "playerNickname='" + playerNickname + '\'' +
                ", playerColor='" + playerColor + '\'' +
                ", credit=" + credit +
                ", numAstronaut=" + numAstronaut +
                ", tookComponent=" + tookComponent +
                ", bookedComponentsCount=" + getBookedComponentsCount() +
                ", exposedConnectors=" + exposedConnectors +
                ", cargoCount=" + (cargo != null ? cargo.size() : 0) +
                ", isReady=" + isReady +
                ", position=" + position +
                '}';
    }
}