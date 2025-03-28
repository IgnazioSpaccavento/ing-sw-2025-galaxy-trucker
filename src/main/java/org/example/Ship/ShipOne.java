package org.example.Ship;

import org.example.Components.*;


public class ShipOne extends Ship{
    public ShipOne(){
        super();
        setNotPlaceableInRange(0, 10, 0, 4);
        setNotPlaceableInRange(0, 4, 5, 11);
        setNotPlaceableInRange(5, 10, 10, 11);
        setNotPlaceableInRow(10, new int[]{5, 6, 7, 8, 9});
        setNotPlaceableInRow(5, new int[]{5, 6, 8, 9});
        this.shipMatrix[6][5] = new NotPlaceble();
        this.shipMatrix[6][9] = new NotPlaceble();
        this.shipMatrix[9][7] = new NotPlaceble();
    }

    private void setNotPlaceableInRange(int startX, int endX, int startY, int endY) {
        for (int i = startX; i <= endX; i++) {
            for (int j = startY; j <= endY; j++) {
                this.shipMatrix[i][j] = new NotPlaceble();
            }
        }
    }

    private void setNotPlaceableInRow(int row, int[] columns) {
        for (int col : columns) {
            this.shipMatrix[row][col] = new NotPlaceble();
        }
    }

}
