package org.example.Ship;

import org.example.Components.*;

public class ShipTwo extends Ship{
    private Component shipMatrix[][];

    public ShipTwo(){
        super(2);
        shipMatrix = new Component[5][7];
    }
}
