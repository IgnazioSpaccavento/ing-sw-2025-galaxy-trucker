package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class Cabine extends Component {
    private int numAstronauts;
    private boolean purpleAlien;
    private boolean brownAlien;
    private final boolean isCentral;
    private boolean infected;

    public Cabine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isCentral) {
        super(front, left, right, back, id);
        numAstronauts = 2;
        purpleAlien = false;
        brownAlien = false;
        this.isCentral = isCentral;
    }

    @Override
    public String printComponent() {
        return "🛸 ";
    }

    @Override
    public String printEnemyComponent() {
        return "🛸";
    }

    @Override
    public String showComponent(){
        String result = "┌─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
        result += numAstronauts + "─" + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
        return result;
    }

    public int getNumAstronauts() {
        return numAstronauts;
    }

    public void addAlien(Color color) {
        if(color.equals(Color.PINK)) {
            purpleAlien = true;
        } else {
            brownAlien = true;
        }
        numAstronauts = 1;
    }

    public void setNumAstronauts(int numAstronauts) {
        this.numAstronauts = numAstronauts;
    }

    public boolean getIsCentral(){
        return isCentral;
    }

    public void removeAstronaut(int numAstronautToRemove) {
        if(purpleAlien)
            purpleAlien = false;
        else if(brownAlien)
            brownAlien = false;

        numAstronauts = numAstronauts - numAstronautToRemove;
    }

    // Alien Manager:
    public boolean hasPurpleAlien(){return purpleAlien;}
    public boolean hasBrownAlien(){return brownAlien;}

    public void removeAlien(){
        brownAlien = false;
        purpleAlien = false;
        numAstronauts = 0;
    }
}