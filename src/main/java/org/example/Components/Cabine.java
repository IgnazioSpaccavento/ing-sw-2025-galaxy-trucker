package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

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

    public int getNumAstronauts() {
        return numAstronauts;
    }

    public void addAlien(Color color) {
        System.out.println("Adding alien of color: " + color);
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