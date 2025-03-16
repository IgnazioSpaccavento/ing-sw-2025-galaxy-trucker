package org.example.Ship;

import org.example.Components.*;

public class ShipTwo extends Ship{
    public ShipTwo(){
        super();

        for(int i = 0; i <= 10; i++){
            for(int j = 0; j <= 3; j++){
                this.shipMatrix[i][j] = new NotPlaceble();
            }
        }
        for(int i = 0; i <= 4; i++){
            for(int j = 4; j <= 11; j++){
                this.shipMatrix[i][j] = new NotPlaceble();
            }
        }
        for(int j = 4; j <= 11; j++){
            this.shipMatrix[10][j] = new NotPlaceble();
        }
        for(int i = 5; i <= 9; i++){
            this.shipMatrix[i][11] = new NotPlaceble();
        }
        for(int j = 4; j <= 5; j++){
            this.shipMatrix[5][j] = new NotPlaceble();
        }
        for(int j = 9; j <= 10; j++){
            this.shipMatrix[5][j] = new NotPlaceble();
        }
        this.shipMatrix[9][7] = new NotPlaceble();
        this.shipMatrix[5][7] = new NotPlaceble();
        this.shipMatrix[6][4] = new NotPlaceble();
        this.shipMatrix[6][10] = new NotPlaceble();
    }
}
