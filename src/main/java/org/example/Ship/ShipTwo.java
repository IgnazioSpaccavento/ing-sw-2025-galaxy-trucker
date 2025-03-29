package org.example.Ship;

import org.example.Components.*;

public class ShipTwo extends Ship{
    public ShipTwo(){
        super();
        // Outside:
        setNotPlaceableInRange(0, 4, 0, 11);
        setNotPlaceableInRange(5, 10, 0, 3);
        setNotPlaceableInRange(0, 10, 11, 11);
        setNotPlaceableInRow(10, new int[]{4, 5, 6, 7, 8, 9, 10});
        shipMatrix[5][4] = new NotPlaceble("Not Placeble");
        shipMatrix[5][5] = new NotPlaceble("Not Placeble");
        shipMatrix[6][4] = new NotPlaceble("Not Placeble");
        shipMatrix[5][7] = new NotPlaceble("Not Placeble");
        shipMatrix[5][9] = new NotPlaceble("Not Placeble");
        shipMatrix[5][10] = new NotPlaceble("Not Placeble");
        shipMatrix[6][10] = new NotPlaceble("Not Placeble");
        shipMatrix[9][7] = new NotPlaceble("Not Placeble");

        // Inside:
        setEmptyInRange(7, 8, 4, 10);
        setEmptyInRow(6, new int[]{4, 5, 6, 7, 8, 9, 10});
        setEmptyInRow(9, new int[]{4, 5, 6, 8, 9, 10});
        shipMatrix[5][6] = new Empty("Empty");
        shipMatrix[5][8] = new Empty("Empty");
    }
}
