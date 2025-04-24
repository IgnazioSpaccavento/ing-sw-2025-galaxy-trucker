package org.example.Ship;

import org.example.Components.*;

import java.io.Serializable;

import static org.example.EnumerationType.ConnectionType.*;


public class ShipOne extends Ship implements Serializable {
    public ShipOne(){
        super();
        //Outside:
        setNotPlaceableInRange(0, 10, 0, 4);
        setNotPlaceableInRange(0, 4, 5, 11);
        setNotPlaceableInRange(5, 10, 10, 11);
        setNotPlaceableInRow(10, new int[]{5, 6, 7, 8, 9});
        setNotPlaceableInRow(5, new int[]{5, 6, 8, 9});
        shipMatrix[6][5] = new NotPlaceble(UNIVERSAL,UNIVERSAL,UNIVERSAL,UNIVERSAL,-1);
        shipMatrix[6][9] = new NotPlaceble(UNIVERSAL,UNIVERSAL,UNIVERSAL,UNIVERSAL,-1);
        shipMatrix[9][7] = new NotPlaceble(UNIVERSAL,UNIVERSAL,UNIVERSAL,UNIVERSAL,-1);

        setEmptyInRange(7, 8, 5, 9);
        setEmptyInRow(6, new int[]{6, 7, 8});
        setEmptyInRow(9, new int[]{5, 6, 8, 9});
        shipMatrix[5][7] = new Empty(UNIVERSAL,UNIVERSAL,UNIVERSAL,UNIVERSAL,-2);

        shipMatrix[7][7] = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 0, true);
    }
}
