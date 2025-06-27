package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.Shield;


/**
 * Represents the data required to create a Shield component.
 * This class extends the ComponentData class and provides additional
 * specific properties related to a shield, such as its directional attributes.
 * 
 * <p>The class manages directional properties (dir1 and dir2) that define
 * the shield's orientation and protection capabilities.</p>
 */
public class ShieldData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private int dir1;
    private int dir2;

    /**
     * Default constructor that initializes a new ShieldData instance.
     * Calls the parent class constructor and sets default directional values.
     * Default values are dir1=0 and dir2=1.
     */
    public ShieldData() {
        super();
        this.dir1 = 0;
        this.dir2 = 1;
    }

    /**
     * Retrieves the value of the dir1 directional attribute associated with this shield data.
     *
     * @return the value of dir1
     */
    public int getDir1() {
        return dir1;
    }

    /**
     * Sets the value of the dir1 attribute, which represents a directional property
     * for the shield component.
     *
     * @param dir1 the directional value to set for dir1
     */
    public void setDir1(int dir1) {
        this.dir1 = dir1;
    }

    /**
     * Retrieves the value of the second directional attribute (dir2)
     * associated with this ShieldData object.
     *
     * @return the value of dir2 as an integer
     */
    public int getDir2() {
        return dir2;
    }

    /**
     * Sets the secondary directional attribute for the shield.
     *
     * @param dir2 the new value to assign to the secondary direction attribute
     */
    public void setDir2(int dir2) {
        this.dir2 = dir2;
    }

    /**
     * Creates and initializes a new instance of the {@link Shield} class with connection types
     * parsed from the current component data and additional directional attributes.
     *
     * The created Shield component is configured with four connection types
     * (front, left, right, back) retrieved and parsed from the current component data,
     * as well as the unique identifier of the component. In addition, directional attributes
     * are set based on the properties `dir1` and `dir2` of the current object.
     *
     * @return a {@link Component} object of type {@link Shield} initialized with the parsed
     *         connection types, unique identifier, and directional attributes.
     */
    @Override
    public Component createComponent() {
        Shield shield = new Shield(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
        
        // Set directions from DTO
        shield.setDir1(this.dir1);
        shield.setDir2(this.dir2);
        
        return shield;
    }

    /**
     * Provides a string representation of the ShieldData object, including details about
     * its identifier, type, discovery status, and directional attributes.
     *
     * @return a string representation of the ShieldData object, consisting of its id,
     *         type, discovered status, dir1, and dir2 attributes.
     */
    @Override
    public String toString() {
        return "ShieldData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", dir1=" + dir1 +
                ", dir2=" + dir2 +
                '}';
    }
} 