package org.example.Ship;

import java.io.Serializable;

import org.example.Components.Cabine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;

public class ShipTwo extends Ship implements Serializable {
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

    }
}
