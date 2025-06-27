package org.example.Network.DTO.Component;

import org.example.Components.Cabine;
import org.example.Components.Component;


/**
 * CabineData is a specialized class extending ComponentData to represent the specific attributes
 * and behaviors of a cabin component in a modular system.
 *
 * This class provides additional properties and functionality to encapsulate cabin-specific data,
 * such as its central status, the number of astronauts present, the type of alien creatures it
 * contains, its modifiable state, and its positional coordinates.
 *
 * Features include:
 * 1. Managing whether the cabin is central to the system.
 * 2. Tracking the number of astronauts present in the cabin.
 * 3. Identifying whether certain types of aliens (purple or brown) are present.
 * 4. Specifying the cabin's modifiability status.
 * 5. Storing the x and y coordinates of the cabin's position.
 *
 * The class also contains methods to create a corresponding Component object based on the Cabin data,
 * alongside getters and setters for all fields, and an overridden toString method to generate a string
 * representation of the object.
 */
public class CabineData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private boolean isCentral;
    private int numAstronauts;
    private boolean hasPurpleAlien;
    private boolean hasBrownAlien;
    private boolean canBeModified;
    private int x, y;

    /**
     * Default constructor that initializes a new CabineData instance.
     * Calls the parent class constructor to set up basic component data.
     */
    public CabineData() {
        super();
    }

    /**
     * Constructor that creates a CabineData instance with all specified properties.
     * 
     * @param id the unique identifier of the component
     * @param type the type of the component
     * @param discovered whether the component has been discovered
     * @param isCentral whether the cabin is central to the system
     * @param numAstronauts the number of astronauts in the cabin
     * @param hasPurpleAlien whether the cabin contains a purple alien
     * @param hasBrownAlien whether the cabin contains a brown alien
     * @param canBeModified whether the cabin can be modified
     * @param x the x-coordinate of the cabin's position
     * @param y the y-coordinate of the cabin's position
     */
    public CabineData(int id, String type, boolean discovered, boolean isCentral, int numAstronauts,
                      boolean hasPurpleAlien, boolean hasBrownAlien, boolean canBeModified, int x, int y) {
        super(id, type, discovered);
        this.isCentral = isCentral;
        this.numAstronauts = numAstronauts;
        this.hasPurpleAlien = hasPurpleAlien;
        this.hasBrownAlien = hasBrownAlien;
        this.canBeModified = canBeModified;
        this.x = x;
        this.y = y;
    }

    /**
     * Creates a new instance of the {@link Component} class, specifically a {@link Cabine} object.
     * The method initializes the Cabine with connection types for each direction (front, left, right, back),
     * the unique identifier, and a central flag, all derived from the related class properties and helper methods.
     *
     * @return A {@link Cabine} object initialized with the current state of the class.
     */
    @Override
    public Component createComponent() {
        return new Cabine(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            isCentral
        );
    }

    /**
     * Sets whether the cabin is central or not.
     *
     * @param central a boolean value indicating if the cabin is central (true) or not (false)
     */
    public void setCentral(boolean central) {
        isCentral = central;
    }

    /**
     * Retrieves the number of astronauts associated with this instance.
     *
     * @return the number of astronauts as an integer
     */
    public int getNumAstronauts() {
        return numAstronauts;
    }
    /**
     * Sets the number of astronauts associated with the cabin data.
     *
     * @param numAstronauts the number of astronauts to set
     */
    public void setNumAstronauts(int numAstronauts) {
        this.numAstronauts = numAstronauts;
    }

    /**
     * Checks if the cabin contains a purple alien.
     *
     * @return true if the cabin has a purple alien, false otherwise
     */
    public boolean isHasPurpleAlien() {
        return hasPurpleAlien;
    }
    /**
     * Sets whether the cabine contains a purple alien.
     *
     * @param hasPurpleAlien a boolean value indicating the presence of a purple alien.
     */
    public void setHasPurpleAlien(boolean hasPurpleAlien) {
        this.hasPurpleAlien = hasPurpleAlien;
    }

    /**
     * Checks if the component has a brown alien present.
     *
     * @return true if a brown alien is present, false otherwise.
     */
    public boolean isHasBrownAlien() {
        return hasBrownAlien;
    }
    /**
     * Sets the presence of a brown alien in the cabin.
     *
     * @param hasBrownAlien a boolean value indicating whether a brown alien is present.
     *                      If true, a brown alien is present; otherwise, it is not.
     */
    public void setHasBrownAlien(boolean hasBrownAlien) {
        this.hasBrownAlien = hasBrownAlien;
    }

    /**
     * Retrieves the x-coordinate value of the component.
     *
     * @return the x-coordinate as an integer
     */
    public int getX() { return x; }
    /**
     * Sets the value of the x coordinate.
     *
     * @param x the new value for the x coordinate
     */
    public void setX(int x) { this.x = x; }

    /**
     * Retrieves the y-coordinate of the component.
     *
     * @return the y-coordinate value.
     */
    public int getY() { return y; }
    /**
     * Sets the y-coordinate value for this object.
     *
     * @param y the y-coordinate to set
     */
    public void setY(int y) { this.y = y; }

    /**
     * Checks if the cabin can be modified.
     *
     * @return true if the cabin can be modified, false otherwise
     */
    public boolean isCanBeModified() {
        return canBeModified;
    }

    /**
     * Sets whether the cabin can be modified.
     *
     * @param canBeModified a boolean value indicating if the cabin can be modified
     */
    public void setCanBeModified(boolean canBeModified) {
        this.canBeModified = canBeModified;
    }

    /**
     * Returns a string representation of the CabineData object.
     * The string includes the id, type, discovery status, central status, number of astronauts,
     * presence of purple and brown aliens, modifiability, and position coordinates.
     *
     * @return A string representation of the CabineData object, including its properties.
     */
    @Override
    public String toString() {
        return "CabineData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", isCentral=" + isCentral +
                ", numAstronauts=" + numAstronauts +
                ", hasPurpleAlien=" + hasPurpleAlien +
                ", hasBrownAlien=" + hasBrownAlien +
                "modifiable =" + canBeModified +
                "position=(" + x + "," + y + ")" +
                '}';
    }
} 