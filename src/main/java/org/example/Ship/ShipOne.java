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

    public void setShip(){
        shipMatrix[5][8] = new DoubleCannon(FUNCTION, SMOOTH, SINGLE, UNIVERSAL, 128);
        shipMatrix[6][6] = new StructuralModules(SINGLE, UNIVERSAL, UNIVERSAL, SINGLE, 55);
        shipMatrix[6][7] = new StructuralModules(UNIVERSAL, UNIVERSAL, DOUBLE, DOUBLE, 60);
        shipMatrix[6][8] = new Cabine(DOUBLE, UNIVERSAL, SMOOTH, DOUBLE, 50, false);
        shipMatrix[7][5] = new Cabine(SINGLE, SINGLE, DOUBLE, SINGLE, 36, false);
        shipMatrix[7][6] = new SingleEngine(SINGLE, UNIVERSAL, DOUBLE, FUNCTION, 83);
        shipMatrix[7][8] = new VitalSupport(UNIVERSAL, SINGLE, SINGLE, DOUBLE, 7, Color.BLACK);
        shipMatrix[7][9] = new SingleCannon(FUNCTION, SINGLE, SMOOTH, DOUBLE, 113);
        shipMatrix[8][5] = new CargoHold(SINGLE, SINGLE, SMOOTH, DOUBLE, 31, false, 3);
        shipMatrix[8][7] = new CargoHold(DOUBLE, UNIVERSAL, DOUBLE, DOUBLE, 66, true, 1);
        shipMatrix[8][8] = new Cabine(DOUBLE, DOUBLE, SINGLE, DOUBLE, 50, false);
        shipMatrix[8][9] = new BatteryComponent(UNIVERSAL, SINGLE, SMOOTH, SMOOTH, 5, 2);
        shipMatrix[9][5] = new SingleEngine(UNIVERSAL, DOUBLE, SINGLE, FUNCTION, 87);
        shipMatrix[9][6] = new SingleCannon(FUNCTION, UNIVERSAL, SMOOTH, DOUBLE, 124);
        shipMatrix[9][9] = new DoubleEngine(SMOOTH, UNIVERSAL, SMOOTH, FUNCTION, 89);
        shipMatrix[9][8] = new VitalSupport(DOUBLE, DOUBLE, DOUBLE, SMOOTH, 8, Color.PINK);

        for (int i = 0; i < shipMatrix.length; i++) {
            for (int j = 0; j < shipMatrix[i].length; j++) {
                Component c = shipMatrix[i][j];
                if (!(i == 7 && j == 7) && c != null && c.getId() != -2 && c.getId() != -1) {
                    putComponent(i, j, c);
                }
            }
        }
    }
}