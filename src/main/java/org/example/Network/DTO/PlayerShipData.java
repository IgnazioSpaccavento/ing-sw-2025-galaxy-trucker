
package org.example.Network.DTO;

import java.awt.Color;
import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;

public class PlayerShipData implements Serializable {
    private static final long serialVersionUID = 1L;

    private String playerNickname;
    private String playerColor;
    private Color color;
    private int credit;
    private int numAstronaut;
    private Integer tookComponent;
    private List<Integer> bookedComponents;
    private ComponentData[][] shipGrid;
    private boolean isReady;
    private int position;

    // Campi aggiunti per risolvere gli errori
    private int exposedConnectors;
    private List<String> cargoList;
    private List<Color> cargo;
    private List<ComponentData> lostComponents;
    private int bookableComponentsLeft;
    private boolean hasTookComponent;

    public PlayerShipData() {
        this.bookedComponents = new ArrayList<>();
        this.shipGrid = new ComponentData[15][15];
        this.isReady = false;
        this.position = -1;
        this.cargoList = new ArrayList<>();
        this.cargo = new ArrayList<>();
        this.lostComponents = new ArrayList<>();
        this.exposedConnectors = 0;
        this.bookableComponentsLeft = 2;
        this.hasTookComponent = false;
    }

    // Getters and Setters base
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

    public Integer getTookComponent() {
        return tookComponent;
    }

    public void setTookComponent(Integer tookComponent) {
        this.tookComponent = tookComponent;
    }

    public List<Integer> getBookedComponents() {
        return bookedComponents;
    }

    public void setBookedComponents(List<Integer> bookedComponents) {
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

    // Metodi aggiunti per risolvere gli errori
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
        return hasTookComponent;
    }

    public void setHasTookComponent(boolean hasTookComponent) {
        this.hasTookComponent = hasTookComponent;
    }

    // Utility methods
    public void addBookedComponent(int componentId) {
        if (bookedComponents == null) {
            bookedComponents = new ArrayList<>();
        }
        if (!bookedComponents.contains(componentId)) {
            bookedComponents.add(componentId);
        }
    }

    public void removeBookedComponent(int componentId) {
        if (bookedComponents != null) {
            bookedComponents.remove(Integer.valueOf(componentId));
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
        this.tookComponent = null;
        this.hasTookComponent = false;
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

    public PlayerShipData copy() {
        PlayerShipData copy = new PlayerShipData();
        copy.setPlayerNickname(this.playerNickname);
        copy.setPlayerColor(this.playerColor);
        copy.setColor(this.color);
        copy.setCredit(this.credit);
        copy.setNumAstronaut(this.numAstronaut);
        copy.setTookComponent(this.tookComponent);
        copy.setBookedComponents(new ArrayList<>(this.bookedComponents));
        copy.setReady(this.isReady);
        copy.setPosition(this.position);
        copy.setExposedConnectors(this.exposedConnectors);
        copy.setCargoList(new ArrayList<>(this.cargoList));
        copy.setCargo(new ArrayList<>(this.cargo));
        copy.setLostComponents(new ArrayList<>(this.lostComponents));
        copy.setBookableComponentsLeft(this.bookableComponentsLeft);
        copy.setHasTookComponent(this.hasTookComponent);

        // Deep copy della griglia
        ComponentData[][] gridCopy = new ComponentData[shipGrid.length][shipGrid[0].length];
        for (int i = 0; i < shipGrid.length; i++) {
            System.arraycopy(shipGrid[i], 0, gridCopy[i], 0, shipGrid[i].length);
        }
        copy.setShipGrid(gridCopy);

        return copy;
    }
}