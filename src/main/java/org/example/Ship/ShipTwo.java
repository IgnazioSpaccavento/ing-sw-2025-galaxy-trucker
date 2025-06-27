package org.example.Ship;


import java.awt.*;
import java.io.Serializable;

import org.example.Components.*;
import org.example.Components.Component;
import org.example.Components.Cabine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;

import static org.example.EnumerationType.ConnectionType.*;

/**
 * Represents the second ship type in the Galaxy Trucker game.
 *
 * This ship has a different layout from ShipOne with specific not placeable areas
 * and a central cabin. It extends the abstract Ship class and implements
 * Serializable for network transmission.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ShipTwo extends Ship implements Serializable {
    /**
     * Constructs a new ShipTwo with its predefined layout.
     * Sets up not placeable areas around the edges and places a central cabin.
     */
    public ShipTwo(){
        super();
        // Outside:
        setNotPlaceableInRange(0, 4, 0, 11);
        setNotPlaceableInRange(5, 10, 0, 3);
        setNotPlaceableInRange(0, 10, 11, 11);
        setNotPlaceableInRow(10, new int[]{4, 5, 6, 7, 8, 9, 10});
        shipMatrix[5][4] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[5][5] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[6][4] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[5][7] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[5][9] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[5][10] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[6][10] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[9][7] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);

        // Inside:
        setEmptyInRange(7, 8, 4, 10);
        setEmptyInRow(6, new int[]{4, 5, 6, 7, 8, 9, 10});
        setEmptyInRow(9, new int[]{4, 5, 6, 8, 9, 10});
        shipMatrix[5][6] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
        shipMatrix[5][8] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);
        shipMatrix[7][7] = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 0, true);
        putComponent(7, 7, shipMatrix[7][7]);

        setShip();

    }

    public void setShip(){
        shipMatrix[5][8] = new DoubleCannon(FUNCTION, DOUBLE, SMOOTH, SINGLE, 1);
        shipMatrix[6][6] = new StructuralModules(SMOOTH, SMOOTH, SINGLE, SINGLE, 3);
        shipMatrix[6][7] = new StructuralModules(UNIVERSAL, DOUBLE, SMOOTH, UNIVERSAL, 3);
        shipMatrix[6][8] = new Cabine(UNIVERSAL, DOUBLE, SMOOTH, UNIVERSAL, 5, false);
        shipMatrix[7][4] = new DoubleCannon(FUNCTION, SMOOTH, UNIVERSAL, SINGLE, 2);
        shipMatrix[7][5] = new Cabine(SINGLE, SINGLE, UNIVERSAL, SINGLE, 6, false);
        shipMatrix[7][6] = new SingleEngine(SINGLE, UNIVERSAL, SMOOTH, FUNCTION, 20);
        shipMatrix[7][8] = new VitalSupport(DOUBLE, SINGLE, SINGLE, UNIVERSAL, 7, Color.BLACK);
        shipMatrix[7][9] = new SingleCannon(FUNCTION, SINGLE, SMOOTH, UNIVERSAL, 4);
        shipMatrix[8][5] = new CargoHold(SINGLE, SMOOTH, SMOOTH, UNIVERSAL, 10, true, 2);
        shipMatrix[8][7] = new CargoHold(SINGLE, SINGLE, UNIVERSAL, UNIVERSAL, 11, false, 3);
        shipMatrix[8][8] = new Cabine(UNIVERSAL, DOUBLE, SINGLE, UNIVERSAL, 8, false);
        shipMatrix[8][9] = new BatteryComponent(SINGLE, SINGLE, SMOOTH, UNIVERSAL, 8, 3);
        shipMatrix[9][5] = new SingleEngine(SINGLE, SINGLE, UNIVERSAL, SINGLE, 6);
        shipMatrix[9][6] = new SingleCannon(FUNCTION, UNIVERSAL, SMOOTH, SMOOTH, 10);
        shipMatrix[9][9] = new DoubleEngine(UNIVERSAL, UNIVERSAL, FUNCTION, SMOOTH, 12);
        shipMatrix[9][8] = new VitalSupport(UNIVERSAL, DOUBLE, UNIVERSAL, SMOOTH, 8, Color.PINK);

        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                Component c = shipMatrix[i][j];
                if(i == 7 && j == 7){
                    continue;
                }
                if (c != null && c.getId() != -2 && c.getId() != -1) {
                    putComponent(i, j, c);
                }
            }
        }
    }

}
