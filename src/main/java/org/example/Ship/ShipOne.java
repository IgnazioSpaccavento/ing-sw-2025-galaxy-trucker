package org.example.Ship;

import org.example.Components.*;

public class ShipOne extends Ship{
    private Component shipMatrix[][];

    public ShipOne(){
        super(1);
        shipMatrix = new Component[5][5];
    }
}
