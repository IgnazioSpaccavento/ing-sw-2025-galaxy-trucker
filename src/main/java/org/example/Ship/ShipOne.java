package org.example.Ship;

import java.awt.Color;
import java.io.Serializable;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.StructuralModules;
import org.example.Components.VitalSupport;
import static org.example.EnumerationType.ConnectionType.DOUBLE;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SINGLE;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;


public class ShipOne extends Ship implements Serializable {
    public ShipOne(){
        super();
        //Outside:
        setNotPlaceableInRange(0, 10, 0, 4);
        setNotPlaceableInRange(0, 4, 5, 11);
        setNotPlaceableInRange(5, 10, 10, 11);
        setNotPlaceableInRow(10, new int[]{5, 6, 7, 8, 9});
        setNotPlaceableInRow(5, new int[]{5, 6, 8, 9});
        shipMatrix[6][5] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[6][9] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);
        shipMatrix[9][7] = new NotPlaceble(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-1);

        setEmptyInRange(7, 8, 5, 9);
        setEmptyInRow(6, new int[]{6, 7, 8});
        setEmptyInRow(9, new int[]{5, 6, 8, 9});
        shipMatrix[5][7] = new Empty(SMOOTH,SMOOTH,SMOOTH,SMOOTH,-2);

        shipMatrix[7][7] = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 0, true);
        putComponent(7, 7, shipMatrix[7][7]);

        //setShip();
    }
}