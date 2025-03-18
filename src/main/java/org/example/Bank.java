package org.example;

import org.example.AdventureCard.*;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Dimension.SMALL;
import static org.example.EnumerationType.Direction.*;
import static org.example.EnumerationType.Direction.RIGHT;

public class Bank {
    private int yellowCargo;
    private int redCargo;
    private int greenCargo;
    private int blueCargo;

    public Bank(){
        this.yellowCargo = 17;
        this.redCargo = 12;
        this.greenCargo = 13;
        this.blueCargo = 14;
    }

    public boolean checkCargo(int cargo){
        return true;
    }

    public int editCargo(Color color, int cargo){
        return 1;
    }

}