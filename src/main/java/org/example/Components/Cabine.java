package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;

public class Cabine extends Component {
    private int numAstronauts;
    private boolean purpleAlien;
    private boolean brownAlien;
    private boolean isCentral;
    private boolean infected;

    public Cabine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isCentral) {
        super(front, left, right, back, id);
        numAstronauts = 0;
        purpleAlien = false;
        brownAlien = false;
        this.isCentral = isCentral;
    }

    @Override
    public String showComponent(){return "Cabine! ID: " + getId();}

    @Override
    public String printComponent() {
        return " 🛸" + printDirection() + " ";
    }

    public int getNumAstronauts() {
        return numAstronauts;
    }

    public void addAlien(Color color) {
        if(color.equals(Color.PINK)) {
            purpleAlien = true;
        } else if(color.equals(Color.BLACK)) {
            brownAlien = true;
        }
        numAstronauts++;
    }

    public void setNumAstronauts(int numAstronauts) {
        this.numAstronauts = numAstronauts;
    }

    public boolean getIsCentral(){
        return isCentral;
    }

    public void removeAstronaut(int numAstronautToRemove) {
        if(purpleAlien == true)
            purpleAlien = false;
        else if(brownAlien == true)
            brownAlien = false;

        numAstronauts = numAstronauts - numAstronautToRemove;
    }

    // Alien Manager:
    public boolean hasPurpleAlien(){return purpleAlien;}
    public boolean hasBrownAlien(){return brownAlien;}

}