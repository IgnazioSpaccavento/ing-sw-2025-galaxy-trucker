package org.example.Ship;

import org.example.Components.*;


public class ShipOne extends Ship{
    public ShipOne(){
        super();
        //Outside:
        setNotPlaceableInRange(0, 10, 0, 4);
        setNotPlaceableInRange(0, 4, 5, 11);
        setNotPlaceableInRange(5, 10, 10, 11);
        setNotPlaceableInRow(10, new int[]{5, 6, 7, 8, 9});
        setNotPlaceableInRow(5, new int[]{5, 6, 8, 9});
        shipMatrix[6][5] = new NotPlaceble("Not Placeble");
        shipMatrix[6][9] = new NotPlaceble("Not Placeble");
        shipMatrix[9][7] = new NotPlaceble("Not Placeble");

        setEmptyInRange(5, 9, 7, 8);
        setEmptyInRow(7, new int[]{5, 6, 8, 9});
        setEmptyInRow(6, new int[]{6, 7, 8});
        shipMatrix[5][7] = new Empty("Empty");
    }


}
