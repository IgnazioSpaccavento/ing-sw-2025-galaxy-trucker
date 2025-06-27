package org.example.Ship;

import java.io.Serializable;

import org.example.Components.Cabine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;

/**
 * Represents the first ship type in the Galaxy Trucker game.
 *
 * This ship has a specific layout with not placeable areas around the edges
 * and a central cabin. It extends the abstract Ship class and implements
 * Serializable for network transmission.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ShipOne extends Ship implements Serializable {
    /**
     * Constructs a new ShipOne with its predefined layout.
     * Sets up not placeable areas around the edges and places a central cabin.
     */
    public ShipOne(){
        super();

        // Outside:
        setNotPlaceableInRange(0, 10, 0, 4);
        setNotPlaceableInRange(0, 4, 5, 11);
        setNotPlaceableInRange(5, 10, 10, 11);
        setNotPlaceableInRow(10, new int[]{5, 6, 7, 8, 9});
        setNotPlaceableInRow(5, new int[]{5, 6, 8, 9});
        shipMatrix[6][5] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[6][9] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[9][7] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);

        // Inside:
        setEmptyInRange(7, 8, 5, 9);
        setEmptyInRow(6, new int[]{6, 7, 8});
        setEmptyInRow(9, new int[]{5, 6, 8, 9});
        shipMatrix[5][7] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);

        shipMatrix[7][7] = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 0, true);
        putComponent(7, 7, shipMatrix[7][7]);

    }

}