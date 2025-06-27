package org.example.Network.DTO;

import java.awt.Color;
import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.example.Network.DTO.Component.ComponentData;

/**
 * DTO (Data Transfer Object) class that represents player ship data.
 * This class contains all the information necessary to represent the state
 * of a player ship during network data transmission.
 * 
 * <p>The class implements Serializable to allow object transmission through the network
 * and includes methods to manage components, cargo, astronauts and other ship properties.</p>
 * 
 * @version 1.0
 * @since 1.0
 * @see ComponentData
 * @see Serializable
 */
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

    /**
     * Default constructor that initializes all fields with default values.
     * Creates a new instance of PlayerShipData with empty lists and appropriate initial values.
     */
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

    /**
     * Returns the nickname of the ship's owner player.
     * 
     * @return the player's nickname
     */
    public String getPlayerNickname() {
        return playerNickname;
    }

    /**
     * Sets the nickname of the ship's owner player.
     * 
     * @param playerNickname the player's nickname
     */
    public void setPlayerNickname(String playerNickname) {
        this.playerNickname = playerNickname;
    }

    /**
     * Returns the player's color as a string.
     * 
     * @return the player's color
     */
    public String getPlayerColor() {
        return playerColor;
    }

    /**
     * Sets the player's color as a string.
     * 
     * @param playerColor the player's color
     */
    public void setPlayerColor(String playerColor) {
        this.playerColor = playerColor;
    }

    /**
     * Returns the player's color as a Color object.
     * 
     * @return the player's color
     */
    public Color getColor() {
        return color;
    }

    /**
     * Sets the player's color as a Color object.
     * 
     * @param color the player's color
     */
    public void setColor(Color color) {
        this.color = color;
    }

    /**
     * Returns the player's credit amount.
     * 
     * @return the credit amount
     */
    public int getCredit() {
        return credit;
    }

    /**
     * Sets the player's credit amount.
     * 
     * @param credit the credit amount
     */
    public void setCredit(int credit) {
        this.credit = credit;
    }

    /**
     * Returns the number of astronauts on board the ship.
     * 
     * @return the number of astronauts
     */
    public int getNumAstronaut() {
        return numAstronaut;
    }

    /**
     * Sets the number of astronauts on board the ship.
     * 
     * @param numAstronaut the number of astronauts
     */
    public void setNumAstronaut(int numAstronaut) {
        this.numAstronaut = numAstronaut;
    }

    /**
     * Returns the component that the player has taken.
     * 
     * @return the taken component, or null if no component has been taken
     */
    public ComponentData getTookComponent() {
        return tookComponent;
    }

    /**
     * Sets the component that the player has taken.
     * 
     * @param tookComponent the taken component
     */
    public void setTookComponent(ComponentData tookComponent) {
        this.tookComponent = tookComponent;
    }

    /**
     * Returns the list of components booked by the player.
     * 
     * @return the list of booked components, never null
     */
    public List<ComponentData> getBookedComponents() {
        return bookedComponents;
    }

    /**
     * Sets the list of components booked by the player.
     * If the parameter is null, an empty list is created.
     * 
     * @param bookedComponents the list of booked components
     */
    public void setBookedComponents(List<ComponentData> bookedComponents) {
        this.bookedComponents = bookedComponents != null ? bookedComponents : new ArrayList<>();
    }

    /**
     * Returns the ship grid with positioned components.
     * 
     * @return the 12x12 ship grid
     */
    public ComponentData[][] getShipGrid() {
        return shipGrid;
    }

    /**
     * Sets the ship grid with positioned components.
     * 
     * @param shipGrid the 12x12 ship grid
     */
    public void setShipGrid(ComponentData[][] shipGrid) {
        this.shipGrid = shipGrid;
    }

    /**
     * Checks if the ship is ready for the game.
     * 
     * @return true if the ship is ready, false otherwise
     */
    public boolean isReady() {
        return isReady;
    }

    /**
     * Sets the ship's readiness status.
     * 
     * @param ready true if the ship is ready, false otherwise
     */
    public void setReady(boolean ready) {
        isReady = ready;
    }

    /**
     * Returns the ship's position in the game.
     * 
     * @return the ship's position (-1 if not positioned)
     */
    public int getPosition() {
        return position;
    }

    /**
     * Sets the ship's position in the game.
     * 
     * @param position the ship's position
     */
    public void setPosition(int position) {
        this.position = position;
    }

    /**
     * Returns the number of exposed connectors on the ship.
     * 
     * @return the number of exposed connectors
     */
    public int getExposedConnectors() {
        return exposedConnectors;
    }

    /**
     * Sets the number of exposed connectors on the ship.
     * 
     * @param exposedConnectors the number of exposed connectors
     */
    public void setExposedConnectors(int exposedConnectors) {
        this.exposedConnectors = exposedConnectors;
    }

    /**
     * Returns the list of cargo as strings.
     * 
     * @return the list of cargo as strings, never null
     */
    public List<String> getCargoList() {
        return cargoList;
    }

    /**
     * Sets the list of cargo as strings.
     * If the parameter is null, an empty list is created.
     * 
     * @param cargoList the list of cargo as strings
     */
    public void setCargoList(List<String> cargoList) {
        this.cargoList = cargoList != null ? cargoList : new ArrayList<>();
    }

    /**
     * Returns the list of cargo as Color objects.
     * 
     * @return the list of cargo as colors, never null
     */
    public List<Color> getCargo() {
        return cargo;
    }

    /**
     * Sets the list of cargo as Color objects.
     * If the parameter is null, an empty list is created.
     * 
     * @param cargo the list of cargo as colors
     */
    public void setCargo(List<Color> cargo) {
        this.cargo = cargo != null ? cargo : new ArrayList<>();
    }

    /**
     * Returns the list of components lost by the ship.
     * 
     * @return the list of lost components, never null
     */
    public List<ComponentData> getLostComponents() {
        return lostComponents;
    }

    /**
     * Sets the list of components lost by the ship.
     * If the parameter is null, an empty list is created.
     * 
     * @param lostComponents the list of lost components
     */
    public void setLostComponents(List<ComponentData> lostComponents) {
        this.lostComponents = lostComponents != null ? lostComponents : new ArrayList<>();
    }

    /**
     * Returns the number of bookable components remaining.
     * 
     * @return the number of bookable components remaining
     */
    public int getBookableComponentsLeft() {
        return bookableComponentsLeft;
    }

    /**
     * Sets the number of bookable components remaining.
     * 
     * @param bookableComponentsLeft the number of bookable components remaining
     */
    public void setBookableComponentsLeft(int bookableComponentsLeft) {
        this.bookableComponentsLeft = bookableComponentsLeft;
    }

    /**
     * Checks if the player has taken a component.
     * 
     * @return true if the player has taken a component, false otherwise
     */
    public boolean isHasTookComponent() {
        return tookComponent != null;
    }

    /**
     * Sets if the player has taken a component.
     * 
     * @param hasTookComponent true if the player has taken a component, false otherwise
     */
    public void setHasTookComponent(boolean hasTookComponent) {
        this.hasTookComponent = hasTookComponent;
    }

    /**
     * Adds a component to the list of booked components.
     * If the component is already present, it is not added as a duplicate.
     * 
     * @param component the component to add
     */
    public void addBookedComponent(ComponentData component) {
        if (bookedComponents == null) {
            bookedComponents = new ArrayList<>();
        }
        if (!bookedComponents.contains(component)) {
            bookedComponents.add(component);
        }
    }

    /**
     * Removes a component from the list of booked components by ID.
     * 
     * @param componentId the ID of the component to remove
     */
    public void removeBookedComponent(int componentId) {
        if (bookedComponents != null) {
            bookedComponents.removeIf(comp -> comp.getId() == componentId);
        }
    }

    /**
     * Checks if a component is present in the list of booked components.
     * 
     * @param componentId the ID of the component to check
     * @return true if the component is booked, false otherwise
     */
    public boolean hasBookedComponent(int componentId) {
        return bookedComponents != null && bookedComponents.contains(componentId);
    }

    /**
     * Returns the number of booked components.
     * 
     * @return the number of booked components
     */
    public int getBookedComponentsCount() {
        return bookedComponents != null ? bookedComponents.size() : 0;
    }

    /**
     * Checks if the player has taken a component.
     * 
     * @return true if the player has taken a component, false otherwise
     */
    public boolean hasTookComponent() {
        return tookComponent != null || hasTookComponent;
    }

    /**
     * Removes the component taken by the player.
     */
    public void clearTookComponent() {
        tookComponent = null;
    }

    /**
     * Checks if a position is valid in the ship grid.
     * 
     * @param x the x coordinate
     * @param y the y coordinate
     * @return true if the position is valid, false otherwise
     */
    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < shipGrid.length && y >= 0 && y < shipGrid[0].length;
    }

    /**
     * Returns the component present at a specific position in the grid.
     * 
     * @param x the x coordinate
     * @param y the y coordinate
     * @return the component at the specified position, or null if the position is not valid
     */
    public ComponentData getComponentAt(int x, int y) {
        if (isValidPosition(x, y)) {
            return shipGrid[x][y];
        }
        return null;
    }

    /**
     * Places a component at a specific position in the grid.
     * 
     * @param x the x coordinate
     * @param y the y coordinate
     * @param component the component to place
     */
    public void setComponentAt(int x, int y, ComponentData component) {
        if (isValidPosition(x, y)) {
            shipGrid[x][y] = component;
        }
    }

    /**
     * Returns the list of positions of incorrectly positioned components.
     * 
     * @return the list of incorrect positions, never null
     */
    public List<Point> getIncorrectComponentPositions() {
        return incorrectComponentPositions;
    }

    /**
     * Sets the list of positions of incorrectly positioned components.
     * If the parameter is null, an empty list is created.
     * 
     * @param incorrectComponentPositions the list of incorrect positions
     */
    public void setIncorrectComponentPositions(List<Point> incorrectComponentPositions) {
        this.incorrectComponentPositions = incorrectComponentPositions != null ? incorrectComponentPositions : new ArrayList<>();
    }

    /**
     * Checks equality between two PlayerShipData objects.
     * Two objects are considered equal if they have the same nickname,
     * the same taken component, the same list of booked components
     * and the same ship grid.
     * 
     * @param obj the object to compare
     * @return true if the objects are equal, false otherwise
     */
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

    /**
     * Returns a string representation of the PlayerShipData object.
     * 
     * @return a string representing the object
     */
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