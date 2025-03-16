package org.example.Ship;

import org.example.Components.*;

public class ShipOne extends Ship{
    public ShipOne(){
        super();

        for(int i = 0; i <= 10; i++){
            for(int j = 0; j <= 4; j++){
                this.shipMatrix[i][j] = new NotPlaceble();
            }
        }
        for(int i = 0; i <= 4; i++){
            for(int j = 5; j <= 11; j++){
                this.shipMatrix[i][j] = new NotPlaceble();
            }
        }
        for(int i = 5; i <= 10; i++){
            for(int j = 10; j <= 11; j++){
                this.shipMatrix[i][j] = new NotPlaceble();
            }
        }
        for(int j = 5; j <= 9; j++){
            this.shipMatrix[10][j] = new NotPlaceble();
        }
        for(int j = 5; j <= 6; j++){
            this.shipMatrix[5][j] = new NotPlaceble();
        }
        for(int j = 8; j <= 9; j++){
            this.shipMatrix[5][j] = new NotPlaceble();
        }
        this.shipMatrix[6][5] = new NotPlaceble();
        this.shipMatrix[6][9] = new NotPlaceble();
        this.shipMatrix[9][7] = new NotPlaceble();
    }
}
